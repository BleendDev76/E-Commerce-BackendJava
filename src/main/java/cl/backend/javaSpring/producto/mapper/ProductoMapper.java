package cl.backend.javaSpring.producto.mapper;

import org.springframework.stereotype.Component;

import cl.backend.javaSpring.categoria.mapper.CategoriaMapper;
import cl.backend.javaSpring.categoria.model.Categoria;
import cl.backend.javaSpring.producto.dto.ProductoRequestDTO;
import cl.backend.javaSpring.producto.dto.ProductoResponseDTO;
import cl.backend.javaSpring.producto.model.Producto;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ProductoMapper {

    private final CategoriaMapper categoriaMapper;

    public ProductoResponseDTO toDTO(Producto producto) {
        if (producto == null)
            return null;

        return new ProductoResponseDTO(
                producto.getId(),
                producto.getCodigo(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getStock(),
                producto.getStockCritico(),
                categoriaMapper.toDTO(producto.getCategoria()),
                producto.getImagenUrl(),
                producto.getCreatedAt(),
                producto.getDestacado());
    }

    public Producto toEntity(ProductoRequestDTO dto, Categoria categoria) {
        if (dto == null)
            return null;

        return Producto.builder()
                .codigo(dto.codigo())
                .nombre(dto.nombre())
                .descripcion(dto.descripcion())
                .precio(dto.precio())
                .stock(dto.stock())
                .stockCritico(dto.stockCritico() != null ? dto.stockCritico() : 5)
                .categoria(categoria)
                .imagenUrl(dto.imagenUrl())
                .destacado(dto.destacado() != null ? dto.destacado() : false)
                .build();
    }

    public void updateEntityFromDTO(ProductoRequestDTO dto, Producto producto, Categoria categoria) {
        if (dto == null || producto == null)
            return;

        producto.setCodigo(dto.codigo());
        producto.setNombre(dto.nombre());
        producto.setDescripcion(dto.descripcion());
        producto.setPrecio(dto.precio());
        producto.setStock(dto.stock());
        if (dto.stockCritico() != null)
            producto.setStockCritico(dto.stockCritico());
        producto.setCategoria(categoria);
        producto.setImagenUrl(dto.imagenUrl());
        if (dto.destacado() != null)
            producto.setDestacado(dto.destacado());
    }
}