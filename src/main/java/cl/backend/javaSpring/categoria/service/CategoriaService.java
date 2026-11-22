package cl.backend.javaSpring.categoria.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.backend.javaSpring.categoria.dto.CategoriaRequestDTO;
import cl.backend.javaSpring.categoria.dto.CategoriaResponseDTO;
import cl.backend.javaSpring.categoria.exception.CategoriaNombreDuplicadoException;
import cl.backend.javaSpring.categoria.exception.CategoriaNotFoundException;
import cl.backend.javaSpring.categoria.mapper.CategoriaMapper;
import cl.backend.javaSpring.categoria.model.Categoria;
import cl.backend.javaSpring.categoria.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final CategoriaMapper categoriaMapper;

    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> obtenerTodas() {
        return categoriaRepository
                .findAll()
                .stream()
                .map(categoriaMapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponseDTO obtenerPorId(Long id) {
        return categoriaMapper.toDTO(buscarEntidad(id));
    }

    public CategoriaResponseDTO crear(CategoriaRequestDTO dto) {
        if (categoriaRepository.existsByNombreIgnoreCase(dto.nombre())) {
            throw new CategoriaNombreDuplicadoException(dto.nombre());
        }
        Categoria guardada = categoriaRepository.save(categoriaMapper.toEntity(dto));
        return categoriaMapper.toDTO(guardada);
    }

    public CategoriaResponseDTO actualizar(Long id, CategoriaRequestDTO dto) {
        Categoria existente = buscarEntidad(id);
        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(dto.nombre(), id)) {
            throw new CategoriaNombreDuplicadoException(dto.nombre());
        }
        categoriaMapper.updateEntityFromDTO(dto, existente);
        return categoriaMapper.toDTO(categoriaRepository.save(existente));
    }

    public void eliminar(Long id) {
        if (!categoriaRepository.existsById(id)) {
            throw new CategoriaNotFoundException(id);
        }
        categoriaRepository.deleteById(id);
    }

    public Categoria buscarEntidad(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new CategoriaNotFoundException(id));
    }
}