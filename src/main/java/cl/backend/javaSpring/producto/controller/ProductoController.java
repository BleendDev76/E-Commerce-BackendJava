package cl.backend.javaSpring.producto.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cl.backend.javaSpring.producto.dto.ProductoRequestDTO;
import cl.backend.javaSpring.producto.dto.ProductoResponseDTO;
import cl.backend.javaSpring.producto.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*") // Permite peticiones desde la app de Vite/React
@Tag(name = "Productos", description = "Operaciones CRUD y filtros para el catalogo de productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @Operation(summary = "Listar todos los productos", description = "Retorna la lista completa de productos disponibles en el catalogo.")
    @ApiResponse(responseCode = "200", description = "Lista de productos obtenida con exito")
    @GetMapping
    public ResponseEntity<List<ProductoResponseDTO>> listarTodos() {
        return ResponseEntity.ok(productoService.obtenerTodos());
    }

    @Operation(summary = "Obtener producto por ID", description = "Retorna los detalles de un producto a partir de su ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponseDTO> obtenerPorId(
            @Parameter(description = "ID del producto a buscar", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    @Operation(summary = "Listar productos por categoria", description = "Retorna todos los productos asociados a una categoria especifica.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de productos filtrada con exito"),
            @ApiResponse(responseCode = "404", description = "Categoria no encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<List<ProductoResponseDTO>> listarPorCategoria(
            @Parameter(description = "ID de la categoria a filtrar", example = "1") @PathVariable Long categoriaId) {
        return ResponseEntity.ok(productoService.obtenerPorCategoria(categoriaId));
    }

    @Operation(summary = "Listar productos destacados", description = "Retorna los productos que tienen activo el indicador de destacado.")
    @ApiResponse(responseCode = "200", description = "Lista de productos destacados obtenida con exito")
    @GetMapping("/destacados")
    public ResponseEntity<List<ProductoResponseDTO>> listarDestacados() {
        return ResponseEntity.ok(productoService.obtenerDestacados());
    }

    @Operation(summary = "Crear un nuevo producto", description = "Registra un producto validando los campos y la unicidad del codigo.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado con exito"),
            @ApiResponse(responseCode = "400", description = "Error de validacion en los campos", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Conflicto: el codigo ya esta en uso", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    public ResponseEntity<ProductoResponseDTO> crear(@Valid @RequestBody ProductoRequestDTO dto) {
        ProductoResponseDTO nuevoProducto = productoService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoProducto);
    }

    @Operation(summary = "Actualizar producto existente", description = "Actualiza los datos de un producto existente identificado por su ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado con exito"),
            @ApiResponse(responseCode = "400", description = "Error de validacion en los campos", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Conflicto: el codigo ya esta en uso por otro producto", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponseDTO> actualizar(
            @Parameter(description = "ID del producto a actualizar", example = "1") @PathVariable Long id,
            @Valid @RequestBody ProductoRequestDTO dto) {
        return ResponseEntity.ok(productoService.actualizar(id, dto));
    }

    @Operation(summary = "Eliminar un producto", description = "Elimina permanentemente un producto del catalogo por su ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado con exito"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID del producto a eliminar", example = "1") @PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}