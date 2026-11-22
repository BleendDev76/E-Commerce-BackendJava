
package cl.backend.javaSpring.usuario.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.backend.javaSpring.usuario.model.RolUsuarioEnum;
import cl.backend.javaSpring.usuario.model.UsuariosModel;

public interface UsuarioRepository extends JpaRepository<UsuariosModel, UUID> {

    Optional<UsuariosModel> findByEmail(String email);

    List<UsuariosModel> findByRol(RolUsuarioEnum rol);

}

