-- Piezas que Hibernate no puede crear: enlace con auth.users, trigger de alta,
-- RLS de las tablas publicas y la RPC de borrado de cuenta.
-- Cada sentencia termina en @@ (spring.sql.init.separator).
-- Es idempotente: se puede ejecutar en cada arranque.

alter table public.usuarios enable row level security@@
alter table public.categorias enable row level security@@
alter table public.productos enable row level security@@
alter table public.boletas enable row level security@@
alter table public.detalle_boletas enable row level security@@

-- Defaults y NOT NULL del proyecto viejo. Hibernate crea las columnas sin ellos.
alter table public.usuarios alter column rol set default 'Cliente'@@
alter table public.usuarios alter column created_at set default now()@@
alter table public.usuarios alter column rut set not null@@
alter table public.usuarios alter column nombre set not null@@
alter table public.usuarios alter column apellidos set not null@@
alter table public.usuarios alter column email set not null@@
alter table public.usuarios alter column region set not null@@
alter table public.usuarios alter column comuna set not null@@
alter table public.usuarios alter column direccion set not null@@

alter table public.productos alter column stock_critico set default 5@@
alter table public.productos alter column destacado set default false@@
alter table public.productos alter column created_at set default now()@@

alter table public.productos drop constraint if exists productos_precio_check@@
alter table public.productos add constraint productos_precio_check check (precio >= 0)@@
alter table public.productos drop constraint if exists productos_stock_check@@
alter table public.productos add constraint productos_stock_check check (stock >= 0)@@
alter table public.productos drop constraint if exists productos_stock_critico_check@@
alter table public.productos add constraint productos_stock_critico_check check (stock_critico >= 0)@@

-- Rol del usuario logueado. SECURITY DEFINER para que las politicas puedan
-- consultar `usuarios` sin recursión (y sin que RLS las bloquee).
create or replace function public.obtener_rol()
returns text
language sql
stable
security definer
set search_path = ''
as $$
  select rol from public.usuarios where id = auth.uid();
$$@@

-- El navegador solo lee su fila y edita columnas de perfil. Sin UPDATE sobre
-- `rol`, un cliente no puede autoascenderse desde la consola.
revoke all on public.usuarios from anon@@
revoke all on public.usuarios from authenticated@@
grant select on public.usuarios to authenticated@@
grant update (rut, nombre, apellidos, region, comuna, direccion, fecha_nacimiento, email)
  on public.usuarios to authenticated@@

drop policy if exists usuarios_select_propio on public.usuarios@@
drop policy if exists usuarios_update_propio on public.usuarios@@
drop policy if exists usuarios_select on public.usuarios@@
drop policy if exists usuarios_update on public.usuarios@@

create policy usuarios_select on public.usuarios
  for select to authenticated
  using (
    auth.uid() = id
    or obtener_rol() in ('Administrador', 'Vendedor')
  )@@

-- El administrador puede editar a cualquiera, pero los permisos de columna
-- de arriba siguen sin incluir `rol`: nadie se asciende por la API.
create policy usuarios_update on public.usuarios
  for update to authenticated
  using (auth.uid() = id or obtener_rol() = 'Administrador')
  with check (auth.uid() = id or obtener_rol() = 'Administrador')@@

-- Catalogo: lectura para cualquiera, escritura por rol.
drop policy if exists productos_select_publico on public.productos@@
drop policy if exists productos_insert_rol on public.productos@@
drop policy if exists productos_update_rol on public.productos@@
drop policy if exists productos_delete_admin on public.productos@@

create policy productos_select_publico on public.productos
  for select to anon, authenticated
  using (true)@@

create policy productos_insert_rol on public.productos
  for insert to authenticated
  with check (obtener_rol() in ('Administrador', 'Vendedor'))@@

create policy productos_update_rol on public.productos
  for update to authenticated
  using (obtener_rol() in ('Administrador', 'Vendedor'))
  with check (obtener_rol() in ('Administrador', 'Vendedor'))@@

create policy productos_delete_admin on public.productos
  for delete to authenticated
  using (obtener_rol() = 'Administrador')@@

-- Las tablas creadas por Hibernate no reciben los GRANT que Supabase reparte
-- a anon/authenticated. Sin esto, la API REST responde 401/403 aunque la
-- politica permita la operacion.
grant select on public.productos to anon, authenticated@@
grant insert, update, delete on public.productos to authenticated@@
grant all on public.productos to service_role@@

-- Categorias: lectura publica, igual que el proyecto viejo.
drop policy if exists categorias_select_publico on public.categorias@@
create policy categorias_select_publico on public.categorias
  for select to anon, authenticated
  using (true)@@

grant select on public.categorias to anon, authenticated@@
grant all on public.categorias to service_role@@

grant usage, select on all sequences in schema public
  to anon, authenticated, service_role@@

-- La fila de perfil cuelga de auth.users: al borrar la cuenta, cae sola.
alter table public.usuarios drop constraint if exists usuarios_id_fkey@@
alter table public.usuarios
  add constraint usuarios_id_fkey
  foreign key (id) references auth.users (id) on delete cascade@@

-- Alta: cada usuario nuevo de Auth recibe su perfil con rol Cliente.
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  insert into public.usuarios (
    id, rut, nombre, apellidos, email, fecha_nacimiento,
    region, comuna, direccion, rol, created_at
  )
  values (
    new.id,
    new.raw_user_meta_data ->> 'rut',
    new.raw_user_meta_data ->> 'nombre',
    new.raw_user_meta_data ->> 'apellidos',
    new.email,
    nullif(new.raw_user_meta_data ->> 'fecha_nacimiento', '')::date,
    new.raw_user_meta_data ->> 'region',
    new.raw_user_meta_data ->> 'comuna',
    new.raw_user_meta_data ->> 'direccion',
    'Cliente',
    now()
  )
  on conflict (id) do nothing;

  return new;
end;
$$@@

drop trigger if exists on_auth_user_created on auth.users@@
create trigger on_auth_user_created
  after insert on auth.users
  for each row execute function public.handle_new_user()@@

-- Tablas heredadas del proyecto viejo. Hibernate no las mapea: hoy ningun
-- controlador las usa, pero el esquema queda igual al anterior.
create table if not exists public.pedidos (
  id bigint generated by default as identity primary key,
  estado varchar(30) not null
    check (estado in ('PENDIENTE', 'EN_PREPARACION', 'LISTO', 'ENTREGADO', 'CANCELADO')),
  fecha_pedido timestamp without time zone not null,
  numero_mesa integer,
  observaciones varchar(255),
  tipo_entrega varchar(30) not null
    check (tipo_entrega in ('EN_MESA', 'PARA_LLEVAR', 'DELIVERY')),
  total double precision not null,
  usuario_id bigint not null
)@@

create table if not exists public.detalle_pedidos (
  id bigint generated by default as identity primary key,
  cantidad integer not null,
  notas_especiales varchar(255),
  precio_unitario double precision not null,
  subtotal double precision not null,
  pedido_id bigint not null references public.pedidos (id),
  producto_id bigint not null references public.productos (id)
)@@

alter table public.pedidos enable row level security@@
alter table public.detalle_pedidos enable row level security@@

-- Borrado de la propia cuenta. Rechaza si hay boletas emitidas.
create or replace function public.eliminar_mi_cuenta()
returns void
language plpgsql
security definer
set search_path = ''
as $$
declare
  uid uuid := auth.uid();
begin
  if uid is null then
    raise exception 'No hay una sesion activa.'
      using errcode = '28000';
  end if;

  if exists (select 1 from public.boletas where usuario_id = uid) then
    raise exception 'La cuenta tiene boletas emitidas.'
      using errcode = '23503';
  end if;

  delete from auth.users where id = uid;
end;
$$@@

revoke all on function public.eliminar_mi_cuenta() from public@@
revoke all on function public.eliminar_mi_cuenta() from anon@@
grant execute on function public.eliminar_mi_cuenta() to authenticated@@
