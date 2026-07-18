package com.minimarket.controller;

import com.minimarket.entity.Producto;
import com.minimarket.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Gestión del catálogo de productos del Minimarket")
public class ProductoController {

        @Autowired
        private ProductoService productoService;

        private static final String EJEMPLO_PRODUCTO = "{\n"
                        + "  \"nombre\": \"Leche entera 1L\",\n"
                        + "  \"precio\": 4.5,\n"
                        + "  \"stock\": 120,\n"
                        + "  \"categoria\": { \"id\": 1 }\n"
                        + "}";

        @Operation(summary = "Listar todos los productos", description = "Retorna la lista completa de productos disponibles en el Minimarket")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Lista de productos obtenida exitosamente"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para acceder a este recurso")
        })
        @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO','CLIENTE')")
        @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
        public CollectionModel<EntityModel<Producto>> listarProductos() {
                List<EntityModel<Producto>> productos = productoService.findAll().stream()
                                .map(producto -> EntityModel.of(producto,
                                                linkTo(methodOn(ProductoController.class)
                                                                .obtenerProductoPorId(producto.getId())).withSelfRel(),
                                                linkTo(methodOn(ProductoController.class).listarProductos())
                                                                .withRel("lista-productos")))
                                .collect(Collectors.toList());

                return CollectionModel.of(productos,
                                linkTo(methodOn(ProductoController.class).listarProductos()).withSelfRel());
        }

        @Operation(summary = "Obtener producto por ID", description = "Retorna un producto específico según su identificador")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Producto encontrado"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para acceder a este recurso"),
                        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
        })
        @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO','CLIENTE')")
        @GetMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
        public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(@PathVariable Long id) {
                Producto producto = productoService.findById(id);
                if (producto == null) {
                        return ResponseEntity.notFound().build();
                }
                EntityModel<Producto> model = EntityModel.of(producto,
                                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(id)).withSelfRel(),
                                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("lista-productos"),
                                linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario())
                                                .withRel("inventario"));
                return ResponseEntity.ok(model);
        }

        @Operation(summary = "Agregar un nuevo producto", description = "Crea un nuevo producto en el catálogo del Minimarket")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Producto creado exitosamente"),
                        @ApiResponse(responseCode = "400", description = "Datos del producto inválidos (validación fallida)"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para crear productos")
        })
        @PreAuthorize("hasRole('ADMINISTRADOR')")
        @PostMapping(produces = MediaTypes.HAL_JSON_VALUE)
        public ResponseEntity<EntityModel<Producto>> guardarProducto(
                        @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = Producto.class), examples = @ExampleObject(value = EJEMPLO_PRODUCTO))) @Valid @RequestBody Producto producto) {
                Producto guardado = productoService.save(producto);
                EntityModel<Producto> model = EntityModel.of(guardado,
                                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(guardado.getId()))
                                                .withSelfRel(),
                                linkTo(methodOn(ProductoController.class).listarProductos())
                                                .withRel("lista-productos"));
                return ResponseEntity.status(HttpStatus.CREATED).body(model);
        }

        @Operation(summary = "Actualizar un producto", description = "Actualiza los datos de un producto existente")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Producto actualizado exitosamente"),
                        @ApiResponse(responseCode = "400", description = "Datos del producto inválidos (validación fallida)"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para actualizar productos"),
                        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
        })
        @PreAuthorize("hasRole('ADMINISTRADOR')")
        @PutMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
        public ResponseEntity<EntityModel<Producto>> actualizarProducto(
                        @PathVariable Long id,
                        @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = Producto.class), examples = @ExampleObject(value = EJEMPLO_PRODUCTO))) @Valid @RequestBody Producto producto) {
                Producto existente = productoService.findById(id);
                if (existente == null) {
                        return ResponseEntity.notFound().build();
                }
                producto.setId(id);
                Producto actualizado = productoService.save(producto);
                EntityModel<Producto> model = EntityModel.of(actualizado,
                                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(id)).withSelfRel(),
                                linkTo(methodOn(ProductoController.class).listarProductos())
                                                .withRel("lista-productos"));
                return ResponseEntity.ok(model);
        }

        @Operation(summary = "Eliminar un producto", description = "Elimina un producto del catálogo según su ID")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Producto eliminado exitosamente"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para eliminar productos"),
                        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
        })
        @PreAuthorize("hasRole('ADMINISTRADOR')")
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
                Producto producto = productoService.findById(id);
                if (producto == null) {
                        return ResponseEntity.notFound().build();
                }
                productoService.deleteById(id);
                return ResponseEntity.noContent().build();
        }
}