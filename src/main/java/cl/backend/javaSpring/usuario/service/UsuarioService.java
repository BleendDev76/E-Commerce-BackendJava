package cl.backend.javaSpring.usuario.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.backend.javaSpring.usuario.dto.UsuarioRequestDTO;
import cl.backend.javaSpring.usuario.dto.UsuarioResponseDTO;
import cl.backend.javaSpring.usuario.exception.UsuarioNotFoundException;
import cl.backend.javaSpring.usuario.mapper.UsuarioMapper;
import cl.backend.javaSpring.usuario.model.RolUsuarioEnum;
import cl.backend.javaSpring.usuario.model.UsuariosModel;
import cl.backend.javaSpring.usuario.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    public List<UsuarioResponseDTO> obtenerTodos() {
        return usuarioRepository.findAll()
                .stream()
                .map(usuarioMapper::toResponseDTO)
                .toList();
    }

    public UsuarioResponseDTO obtenerPorId(UUID id) {
        UsuariosModel usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNotFoundException(id));

        return usuarioMapper.toResponseDTO(usuario);
    }

    public UsuarioResponseDTO obtenerPorEmail(String email) {
        UsuariosModel usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsuarioNotFoundException(email));

        return usuarioMapper.toResponseDTO(usuario);
    }

    @Transactional
    public UsuarioResponseDTO actualizar(UUID id, UsuarioRequestDTO dto) {
        UsuariosModel usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNotFoundException(id));

        usuario.setRut(dto.getRut());
        usuario.setNombre(dto.getNombre());
        usuario.setApellidos(dto.getApellidos());
        usuario.setEmail(dto.getEmail());
        usuario.setFechaNacimiento(dto.getFechaNacimiento());
        usuario.setRegion(dto.getRegion());
        usuario.setComuna(dto.getComuna());
        usuario.setDireccion(dto.getDireccion());

        UsuariosModel usuarioActualizado = usuarioRepository.save(usuario);
        return usuarioMapper.toResponseDTO(usuarioActualizado);
    }

    @Transactional
    public void eliminar(UUID id) {
        UsuariosModel usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNotFoundException(id));

        usuarioRepository.delete(usuario);
    }

    @Transactional
    public UsuarioResponseDTO cambiarRol(UUID id, RolUsuarioEnum nuevoRol) {
        UsuariosModel usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNotFoundException(id));

        usuario.setRol(nuevoRol);
        return usuarioMapper.toResponseDTO(usuarioRepository.save(usuario));
    }
}