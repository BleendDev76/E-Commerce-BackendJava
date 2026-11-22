package cl.backend.javaSpring.boleta.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import cl.backend.javaSpring.boleta.dto.BoletaRequestDTO;
import cl.backend.javaSpring.boleta.dto.BoletaResponseDTO;
import cl.backend.javaSpring.boleta.dto.EstadoBoletaRequestDTO;
import cl.backend.javaSpring.boleta.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/boletas")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Boletas", description = "Emision y consulta de boletas de venta con control de stock")
public class BoletaController {

    private final BoletaService boletaService;

    @Operation(summary = "Listar todas las boletas")
    @GetMapping
    public ResponseEntity<List<BoletaResponseDTO>> listarTodas() {
        return ResponseEntity.ok(boletaService.obtenerTodas());
    }

    @Operation(summary = "Obtener boleta por UUID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Boleta encontrada"),
            @ApiResponse(responseCode = "404", description = "Boleta no encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<BoletaResponseDTO> obtenerPorId(
            @PathVariable UUID id,
            Authentication auth) {
        BoletaResponseDTO boleta = boletaService.obtenerPorId(id);
        verificarPropietario(boleta.usuarioId(), auth);
        return ResponseEntity.ok(boleta);
    }

    @Operation(summary = "Listar boletas de un usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial obtenido"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<BoletaResponseDTO>> listarPorUsuario(
            @PathVariable UUID usuarioId,
            Authentication auth) {
        verificarPropietario(usuarioId, auth);
        return ResponseEntity.ok(boletaService.obtenerPorUsuario(usuarioId));
    }

    @Operation(summary = "Emitir una nueva boleta", description = "Valida stock, congela precios unitarios y descuenta inventario en una transaccion.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Boleta emitida con exito"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Usuario o producto no encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Stock insuficiente", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    public ResponseEntity<BoletaResponseDTO> crear(
            @Valid @RequestBody BoletaRequestDTO dto,
            Authentication auth) {
        verificarPropietario(dto.usuarioId(), auth);
        return ResponseEntity.status(HttpStatus.CREATED).body(boletaService.crear(dto));
    }

    @Operation(summary = "Actualizar estado de una boleta", description = "Permite marcar como PAGADA o ANULADA (reponiendo el stock).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado"),
            @ApiResponse(responseCode = "404", description = "Boleta no encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Transicion de estado invalida", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PatchMapping("/{id}/estado")
    public ResponseEntity<BoletaResponseDTO> cambiarEstado(
            @PathVariable UUID id,
            @Valid @RequestBody EstadoBoletaRequestDTO dto) {
        return ResponseEntity.ok(boletaService.cambiarEstado(id, dto));
    }

    private void verificarPropietario(UUID usuarioId, Authentication auth) {
        boolean esAdminOVendedor = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR")
                        || a.getAuthority().equals("ROLE_VENDEDOR"));
        if (!esAdminOVendedor && !usuarioId.toString().equals(auth.getName())) {
            throw new AccessDeniedException("No tienes permiso para operar boletas de otro usuario");
        }
    }
}