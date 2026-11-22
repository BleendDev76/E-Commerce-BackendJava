package cl.backend.javaSpring.usuario.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cl.backend.javaSpring.usuario.dto.CambiarRolRequestDTO;
import cl.backend.javaSpring.usuario.dto.UsuarioRequestDTO;
import cl.backend.javaSpring.usuario.dto.UsuarioResponseDTO;
import cl.backend.javaSpring.usuario.service.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Operaciones relacionadas con los usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    @Operation(summary = "Obtener todos los usuarios")
    public ResponseEntity<List<UsuarioResponseDTO>> obtenerTodos() {
        return ResponseEntity.ok(usuarioService.obtenerTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un usuario por ID")
    public ResponseEntity<UsuarioResponseDTO> obtenerPorId(
            @PathVariable UUID id,
            Authentication auth) {
        verificarAccesoUsuario(id, auth);
        return ResponseEntity.ok(usuarioService.obtenerPorId(id));
    }

    @PatchMapping("/{id}/rol")
    @Operation(summary = "Cambiar el rol de un usuario")
    public ResponseEntity<UsuarioResponseDTO> cambiarRol(
            @PathVariable UUID id,
            @Valid @RequestBody CambiarRolRequestDTO dto) {
        return ResponseEntity.ok(usuarioService.cambiarRol(id, dto.rol()));
    }

    @GetMapping("/email")
    @Operation(summary = "Obtener un usuario por email")
    public ResponseEntity<UsuarioResponseDTO> obtenerPorEmail(
            @RequestParam String email,
            Authentication auth) {
        if (!esAdmin(auth) && auth instanceof JwtAuthenticationToken jwtAuth) {
            String tokenEmail = jwtAuth.getToken().getClaimAsString("email");
            if (tokenEmail != null && !tokenEmail.equalsIgnoreCase(email)) {
                throw new AccessDeniedException("No tienes permiso para consultar este email");
            }
        }
        UsuarioResponseDTO usuario = usuarioService.obtenerPorEmail(email);
        verificarAccesoUsuario(usuario.getId(), auth);
        return ResponseEntity.ok(usuario);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un usuario")
    public ResponseEntity<UsuarioResponseDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody UsuarioRequestDTO dto,
            Authentication auth) {
        verificarAccesoUsuario(id, auth);
        return ResponseEntity.ok(usuarioService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un usuario")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        usuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private boolean esAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"));
    }

    private void verificarAccesoUsuario(UUID targetId, Authentication auth) {
        if (!esAdmin(auth) && !targetId.toString().equals(auth.getName())) {
            throw new AccessDeniedException("No tienes permiso para acceder a este usuario");
        }
    }
}