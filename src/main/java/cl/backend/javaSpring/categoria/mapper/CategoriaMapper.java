package cl.backend.javaSpring.categoria.mapper;

import org.springframework.stereotype.Component;

import cl.backend.javaSpring.categoria.dto.CategoriaRequestDTO;
import cl.backend.javaSpring.categoria.dto.CategoriaResponseDTO;
import cl.backend.javaSpring.categoria.model.Categoria;

@Component
public class CategoriaMapper {

    public CategoriaResponseDTO toDTO(Categoria categoria) {
        if (categoria == null)
            return null;
        return new CategoriaResponseDTO(categoria.getId(), categoria.getNombre(), categoria.getDescripcion());
    }

    public Categoria toEntity(CategoriaRequestDTO dto) {
        if (dto == null)
            return null;
        return Categoria.builder()
                .nombre(dto.nombre())
                .descripcion(dto.descripcion())
                .build();
    }

    public void updateEntityFromDTO(CategoriaRequestDTO dto, Categoria categoria) {
        if (dto == null || categoria == null)
            return;
        categoria.setNombre(dto.nombre());
        categoria.setDescripcion(dto.descripcion());
    }

}
