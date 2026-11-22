package cl.backend.javaSpring.categoria.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cl.backend.javaSpring.categoria.dto.CategoriaRequestDTO;
import cl.backend.javaSpring.categoria.dto.CategoriaResponseDTO;
import cl.backend.javaSpring.categoria.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/categorias")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Categorias", description = "Operaciones CRUD para las categorias de productos")
public class CategoriaController {

    private final CategoriaService categoriaService;

    @Operation(summary = "Listar todas las categorias", description = "Retorna la lista completa de categorias registradas.")
    @ApiResponse(responseCode = "200", description = "Lista de categorias obtenida con exito")
    @GetMapping
    public ResponseEntity<List<CategoriaResponseDTO>> listarTodas() {
        return ResponseEntity.ok(categoriaService.obtenerTodas());
    }

    @Operation(summary = "Obtener categoria por ID", description = "Retorna los detalles de una categoria a partir de su ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoria encontrada"),
            @ApiResponse(responseCode = "404", description = "Categoria no encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> obtenerPorId(
            @Parameter(description = "ID de la categoria a buscar", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(categoriaService.obtenerPorId(id));
    }

    @Operation(summary = "Crear una nueva categoria", description = "Registra una categoria validando los campos y la unicidad del nombre.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Categoria creada con exito"),
            @ApiResponse(responseCode = "400", description = "Error de validacion en los campos", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Conflicto: el nombre de la categoria ya existe", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    public ResponseEntity<CategoriaResponseDTO> crear(@Valid @RequestBody CategoriaRequestDTO dto) {
        CategoriaResponseDTO nuevaCategoria = categoriaService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCategoria);
    }

    @Operation(summary = "Actualizar categoria existente", description = "Actualiza los datos de una categoria existente identificada por su ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoria actualizada con exito"),
            @ApiResponse(responseCode = "400", description = "Error de validacion en los campos", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Categoria no encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Conflicto: el nombre ya esta en uso por otra categoria", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> actualizar(
            @Parameter(description = "ID de la categoria a actualizar", example = "1") @PathVariable Long id,
            @Valid @RequestBody CategoriaRequestDTO dto) {
        return ResponseEntity.ok(categoriaService.actualizar(id, dto));
    }

    @Operation(summary = "Eliminar una categoria", description = "Elimina permanentemente una categoria por su ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Categoria eliminada con exito"),
            @ApiResponse(responseCode = "404", description = "Categoria no encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID de la categoria a eliminar", example = "1") @PathVariable Long id) {
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}