
package cl.backend.javaSpring.usuario.mapper;

import org.springframework.stereotype.Component;

import cl.backend.javaSpring.usuario.dto.UsuarioRequestDTO;
import cl.backend.javaSpring.usuario.dto.UsuarioResponseDTO;
import cl.backend.javaSpring.usuario.model.UsuariosModel;

@Component
public class UsuarioMapper {

    public UsuariosModel toEntity(UsuarioRequestDTO dto) {

        UsuariosModel usuario = new UsuariosModel();

        usuario.setRut(dto.getRut());
        usuario.setNombre(dto.getNombre());
        usuario.setApellidos(dto.getApellidos());
        usuario.setEmail(dto.getEmail());
        usuario.setFechaNacimiento(dto.getFechaNacimiento());
        usuario.setRegion(dto.getRegion());
        usuario.setComuna(dto.getComuna());
        usuario.setDireccion(dto.getDireccion());
        usuario.setRol(dto.getRol());

        return usuario;
    }

    public UsuarioResponseDTO toResponseDTO(UsuariosModel usuario) {

        UsuarioResponseDTO dto = new UsuarioResponseDTO();

        dto.setId(usuario.getId());
        dto.setRut(usuario.getRut());
        dto.setNombre(usuario.getNombre());
        dto.setApellidos(usuario.getApellidos());
        dto.setEmail(usuario.getEmail());
        dto.setFechaNacimiento(usuario.getFechaNacimiento());
        dto.setRegion(usuario.getRegion());
        dto.setComuna(usuario.getComuna());
        dto.setDireccion(usuario.getDireccion());
        dto.setRol(usuario.getRol());
        dto.setCreatedAt(usuario.getCreatedAt());

        return dto;
    }
}

