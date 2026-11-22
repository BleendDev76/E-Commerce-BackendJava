// ProductoService.java
package cl.backend.javaSpring.producto.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.backend.javaSpring.categoria.model.Categoria;
import cl.backend.javaSpring.categoria.service.CategoriaService;
import cl.backend.javaSpring.producto.dto.ProductoRequestDTO;
import cl.backend.javaSpring.producto.dto.ProductoResponseDTO;
import cl.backend.javaSpring.producto.exception.ProductoCodigoDuplicadoException;
import cl.backend.javaSpring.producto.exception.ProductoNotFoundException;
import cl.backend.javaSpring.producto.mapper.ProductoMapper;
import cl.backend.javaSpring.producto.model.Producto;
import cl.backend.javaSpring.producto.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final ProductoMapper productoMapper;
    private final CategoriaService categoriaService;

    @Transactional(readOnly = true)
    public List<ProductoResponseDTO> obtenerTodos() {
        return productoRepository.findAll().stream().map(productoMapper::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponseDTO obtenerPorId(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ProductoNotFoundException(id));
        return productoMapper.toDTO(producto);
    }

    @Transactional(readOnly = true)
    public List<ProductoResponseDTO> obtenerPorCategoria(Long categoriaId) {
        categoriaService.buscarEntidad(categoriaId);
        return productoRepository.findByCategoriaId(categoriaId).stream().map(productoMapper::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoResponseDTO> obtenerDestacados() {
        return productoRepository.findByDestacadoTrue().stream().map(productoMapper::toDTO).toList();
    }

    public ProductoResponseDTO crear(ProductoRequestDTO dto) {
        if (productoRepository.existsByCodigo(dto.codigo())) {
            throw new ProductoCodigoDuplicadoException(dto.codigo());
        }
        Categoria categoria = categoriaService.buscarEntidad(dto.categoriaId());
        Producto guardado = productoRepository.save(productoMapper.toEntity(dto, categoria));
        return productoMapper.toDTO(guardado);
    }

    public ProductoResponseDTO actualizar(Long id, ProductoRequestDTO dto) {
        Producto productoExistente = productoRepository.findById(id)
                .orElseThrow(() -> new ProductoNotFoundException(id));

        if (productoRepository.existsByCodigoAndIdNot(dto.codigo(), id)) {
            throw new ProductoCodigoDuplicadoException(dto.codigo());
        }

        Categoria categoria = categoriaService.buscarEntidad(dto.categoriaId());
        productoMapper.updateEntityFromDTO(dto, productoExistente, categoria);
        return productoMapper.toDTO(productoRepository.save(productoExistente));
    }

    public void eliminar(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new ProductoNotFoundException(id);
        }
        productoRepository.deleteById(id);
    }
}