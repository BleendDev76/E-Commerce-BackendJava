# E-Commerce Backend (Java Spring)

API REST del e-commerce **Sabores de Chile**. Es el backend del frontend
[E-Commerce](https://github.com/Fullstack-2-E-commerce/E-Commerce), una tienda en Vite con
catálogo, carrito y autenticación vía Supabase. Administra categorías, productos,
usuarios, boletas de venta y el stock del inventario.

## Stack

| Componente      | Versión / Detalle                                         |
| :-------------- | :-------------------------------------------------------- |
| Java            | 24                                                        |
| Spring Boot     | 4.1.1 (Web MVC, Data JPA, Validation, Security, Actuator) |
| Base de datos   | PostgreSQL en Supabase (`ddl-auto=update`)                |
| Base de pruebas | H2 en memoria                                             |
| Autenticación   | OAuth2 Resource Server con JWT de Supabase                |
| Documentación   | springdoc OpenAPI 3.1.0 + Swagger UI                      |
| Utilidades      | Lombok, Maven Wrapper                                     |

## Estado de los módulos

| Módulo                      | Estado   | Alcance                                                          |
| :-------------------------- | :------- | :--------------------------------------------------------------- |
| `categoria`                 | Completo | CRUD, unicidad de nombre, `409` si tiene productos asociados     |
| `producto`                  | Completo | CRUD, filtro por categoría y destacados, stock y stock crítico   |
| `usuario`                   | Completo | Perfil, cambio de rol y borrado con permisos por rol             |
| `boleta` / `detalle_boleta` | Completo | Emisión transaccional, descuento de stock y reposición al anular |
| Seguridad                   | Completo | JWT de Supabase, roles `ADMINISTRADOR` / `VENDEDOR` / `CLIENTE`  |

## Cómo correr

Requisitos: **JDK 24** (o superior) y acceso a la base configurada.

```bash
# 1. Variables de entorno
cp .env.example .env        # en Windows: copy .env.example .env
# editar .env y poner DB_PASSWORD (y SUPABASE_JWT_SECRET si usas HS256)

# 2. Levantar en desarrollo (http://localhost:8081)
./mvnw spring-boot:run      # en Windows: .\mvnw.cmd spring-boot:run

# 3. Empaquetar y ejecutar el jar
./mvnw -DskipTests package
java -jar target/javaSpring-0.0.1-SNAPSHOT.jar
```

| Recurso      | URL                                     |
| :----------- | :-------------------------------------- |
| API          | `http://localhost:8081`                 |
| Swagger UI   | `http://localhost:8081/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8081/api-docs`        |
| Health       | `http://localhost:8081/actuator/health` |

### Variables de entorno

| Variable                                                  | Uso                                                        |
| :-------------------------------------------------------- | :--------------------------------------------------------- |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Conexión a PostgreSQL/Supabase                             |
| `SUPABASE_URL`                                            | Proyecto Supabase; se usa para el endpoint JWKS            |
| `SUPABASE_JWT_SECRET`                                     | Si está definido, valida el JWT con HS256; si no, usa JWKS |

El archivo `.env` se carga automáticamente (`spring.config.import`) y está en `.gitignore`.

> **Error `Unable to determine Dialect`**: significa que no se cargó el `.env`, así que
> `DB_PASSWORD` quedó vacío y Hibernate no pudo conectarse. Lanza el comando desde
> `E-Commerce-BackendJava` o revisa que `.env` exista y tenga `DB_PASSWORD`.

## Autenticación y permisos

Los endpoints validan el **JWT de Supabase** en cada request. El rol no viene del
token: se busca en la tabla `usuarios` usando el `sub` (UUID) del token. Si el
usuario no existe, se asume `CLIENTE`.

| Recurso                                                | Público | `CLIENTE`                | `VENDEDOR` / `ADMINISTRADOR` |
| :----------------------------------------------------- | :------ | :----------------------- | :--------------------------- |
| `GET /api/categorias/**`, `GET /api/productos/**`      | ✅      | ✅                       | ✅                           |
| Escritura de categorías y productos                    | ❌      | ❌                       | ✅                           |
| `GET /api/usuarios`, `PATCH /{id}/rol`, `DELETE /{id}` | ❌      | ❌                       | Solo `ADMINISTRADOR`         |
| `GET/PUT /api/usuarios/{id}`, `GET /email`             | ❌      | Solo su propio perfil    | Todos                        |
| `GET /api/boletas`, `PATCH /{id}/estado`               | ❌      | ❌                       | ✅                           |
| Resto de `/api/boletas/**`                             | ❌      | Solo sus propias boletas | ✅                           |
| Swagger UI, `/api-docs`, `/actuator/health`            | ✅      | ✅                       | ✅                           |

Sin token: `401`. Token válido sin permiso: `403`.

## Endpoints

### Categorías — `/api/categorias`

| Método   | Ruta                   | Descripción                         |
| :------- | :--------------------- | :---------------------------------- |
| `GET`    | `/api/categorias`      | Listar todas                        |
| `GET`    | `/api/categorias/{id}` | Obtener por ID                      |
| `POST`   | `/api/categorias`      | Crear                               |
| `PUT`    | `/api/categorias/{id}` | Actualizar                          |
| `DELETE` | `/api/categorias/{id}` | Eliminar (`409` si tiene productos) |

### Productos — `/api/productos`

| Método   | Ruta                                     | Descripción                    |
| :------- | :--------------------------------------- | :----------------------------- |
| `GET`    | `/api/productos`                         | Listar todos                   |
| `GET`    | `/api/productos/{id}`                    | Obtener por ID                 |
| `GET`    | `/api/productos/categoria/{categoriaId}` | Listar por categoría           |
| `GET`    | `/api/productos/destacados`              | Listar destacados              |
| `POST`   | `/api/productos`                         | Crear (requiere `categoriaId`) |
| `PUT`    | `/api/productos/{id}`                    | Actualizar                     |
| `DELETE` | `/api/productos/{id}`                    | Eliminar                       |

### Usuarios — `/api/usuarios`

| Método   | Ruta                            | Descripción               |
| :------- | :------------------------------ | :------------------------ |
| `GET`    | `/api/usuarios`                 | Listar todos (solo admin) |
| `GET`    | `/api/usuarios/{id}`            | Obtener por UUID          |
| `GET`    | `/api/usuarios/email?email=...` | Obtener por email         |
| `PUT`    | `/api/usuarios/{id}`            | Actualizar perfil         |
| `PATCH`  | `/api/usuarios/{id}/rol`        | Cambiar rol (solo admin)  |
| `DELETE` | `/api/usuarios/{id}`            | Eliminar (solo admin)     |

### Boletas — `/api/boletas`

| Método  | Ruta                               | Descripción                         |
| :------ | :--------------------------------- | :---------------------------------- |
| `GET`   | `/api/boletas`                     | Listar todas, más recientes primero |
| `GET`   | `/api/boletas/{id}`                | Obtener por UUID                    |
| `GET`   | `/api/boletas/usuario/{usuarioId}` | Historial de compras                |
| `POST`  | `/api/boletas`                     | Emitir boleta (descuenta stock)     |
| `PATCH` | `/api/boletas/{id}/estado`         | Marcar `PAGADA` o `ANULADA`         |

Al emitir se valida el stock, se congela el `precio_unitario` de cada producto y
se calcula el total en una sola transacción. Anular una boleta repone el stock.
Una boleta `ANULADA` ya no cambia de estado (`409`).

## Estructura del proyecto

```
src/main/java/cl/backend/javaSpring/
├── JavaSpringApplication.java
├── config/            # SecurityConfig, OpenApiConfig
├── categoria/         # controller, service, repository, model, dto, mapper, exception
├── producto/          # idem
├── usuario/           # idem + RolUsuarioConverter
└── boleta/            # idem + detalle_boleta
```

Cada módulo es independiente y repite el mismo esquema de capas. No se exponen
entidades JPA en los endpoints: el contrato son los DTO.

## Modelo de datos

```
categorias 1 ── N productos
usuarios   1 ── N boletas 1 ── N detalle_boletas N ── 1 productos
```

- `categorias`: `id` Long, `nombre` (único, sin distinguir mayúsculas), `descripcion`.
- `productos`: `id` Long, `codigo` (único), `nombre`, `descripcion`, `precio`,
  `stock`, `stock_critico`, `categoria_id`, `imagen_url`, `created_at`, `destacado`.
- `usuarios`: `id` UUID (el mismo `sub` de Supabase Auth), `rut`, `nombre`,
  `apellidos`, `email`, `fecha_nacimiento`, `region`, `comuna`, `direccion`,
  `rol`, `created_at`.
- `boletas`: `id` UUID, `usuario_id`, `fecha_emision`, `total`,
  `estado` (`EMITIDA`, `PAGADA`, `ANULADA`).
- `detalle_boletas`: `id` Long, `boleta_id`, `producto_id`, `cantidad`,
  `precio_unitario`, `subtotal`.

## Convenciones

- **DTOs inmutables**: `record` con validaciones de `jakarta.validation`.
- **Mappers dedicados**: componentes `@Component` (`*Mapper`) que traducen
  entidad ↔ DTO.
- **Errores estandarizados**: `ProblemDetail` (RFC 7807) con un
  `@RestControllerAdvice` por módulo, acotado a su controlador. Códigos usados:
  `400` validación, `404` no encontrado, `409` duplicado o conflicto de estado.
- **Identificadores**: `Long` autoincremental en catálogos; `UUID` en `usuarios`
  (compartido con Supabase Auth) y en `boletas` (evita enumerar comprobantes).

## Pruebas

```bash
./mvnw test        # en Windows: .\mvnw.cmd test
```

7 pruebas: emisión/anulación de boletas con control de stock (`BoletaServiceTest`),
reglas de acceso por rol (`SecurityConfigTest`), borrado de producto con boletas
(`ProductoDeleteConBoletaTest`) y carga del contexto. Corren contra H2 en memoria,
sin tocar Supabase.

## Pendiente

1. Restringir CORS: hoy acepta cualquier origen (`allowedOriginPatterns("*")`).
2. Agregar `SUPABASE_URL` y `SUPABASE_JWT_SECRET` a `.env.example`.
3. Paginación y búsqueda en los listados de productos y boletas.
4. Endpoint de alertas de stock crítico (el repositorio ya tiene la consulta).
5. Migraciones versionadas (Flyway/Liquibase) en lugar de `ddl-auto=update`.

## Equipo

Proyecto de **Fullstack 2**. Repositorio hermano: frontend E-Commerce.
