package com.minimarket.controller;

import com.minimarket.entity.Carrito;
import com.minimarket.service.CarritoService;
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
@RequestMapping("/api/carrito")
@Tag(name = "Carrito", description = "Gestión del carrito de compras de los usuarios")
public class CarritoController {

        @Autowired
        private CarritoService carritoService;

        private static final String EJEMPLO_CARRITO = "{\n"
                        + "  \"usuario\": { \"id\": 1 },\n"
                        + "  \"producto\": { \"id\": 1 },\n"
                        + "  \"cantidad\": 3\n"
                        + "}";

        @Operation(summary = "Listar productos del carrito", description = "Retorna todos los ítems actualmente registrados en el carrito")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Lista del carrito obtenida exitosamente"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para acceder a este recurso")
        })
        @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO','CLIENTE')")
        @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
        public CollectionModel<EntityModel<Carrito>> listarCarrito() {
                List<EntityModel<Carrito>> items = carritoService.findAll().stream()
                                .map(item -> EntityModel.of(item,
                                                linkTo(methodOn(CarritoController.class)
                                                                .obtenerCarritoPorId(item.getId())).withSelfRel(),
                                                linkTo(methodOn(CarritoController.class).listarCarrito())
                                                                .withRel("lista-carrito")))
                                .collect(Collectors.toList());

                return CollectionModel.of(items,
                                linkTo(methodOn(CarritoController.class).listarCarrito()).withSelfRel());
        }

        @Operation(summary = "Obtener ítem del carrito por ID", description = "Retorna un ítem específico del carrito según su identificador")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Ítem del carrito encontrado"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para acceder a este recurso"),
                        @ApiResponse(responseCode = "404", description = "Ítem no encontrado")
        })
        @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO','CLIENTE')")
        @GetMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
        public ResponseEntity<EntityModel<Carrito>> obtenerCarritoPorId(@PathVariable Long id) {
                Carrito carrito = carritoService.findById(id);
                if (carrito == null) {
                        return ResponseEntity.notFound().build();
                }
                EntityModel<Carrito> model = EntityModel.of(carrito,
                                linkTo(methodOn(CarritoController.class).obtenerCarritoPorId(id)).withSelfRel(),
                                linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("lista-carrito"),
                                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(
                                                carrito.getProducto() != null ? carrito.getProducto().getId() : 0L))
                                                .withRel("producto"));
                return ResponseEntity.ok(model);
        }

        @Operation(summary = "Agregar producto al carrito", description = "Añade un nuevo ítem al carrito de compras")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Producto agregado al carrito exitosamente"),
                        @ApiResponse(responseCode = "400", description = "Datos del ítem inválidos (validación fallida)"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para agregar ítems al carrito")
        })
        @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO','CLIENTE')")
        @PostMapping(produces = MediaTypes.HAL_JSON_VALUE)
        public ResponseEntity<EntityModel<Carrito>> agregarProductoAlCarrito(
                        @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = Carrito.class), examples = @ExampleObject(value = EJEMPLO_CARRITO))) @Valid @RequestBody Carrito carrito) {
                Carrito guardado = carritoService.save(carrito);
                EntityModel<Carrito> model = EntityModel.of(guardado,
                                linkTo(methodOn(CarritoController.class).obtenerCarritoPorId(guardado.getId()))
                                                .withSelfRel(),
                                linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("lista-carrito"));
                return ResponseEntity.status(HttpStatus.CREATED).body(model);
        }

        @Operation(summary = "Actualizar ítem del carrito", description = "Modifica la cantidad u otros datos de un ítem en el carrito")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Ítem del carrito actualizado"),
                        @ApiResponse(responseCode = "400", description = "Datos del ítem inválidos (validación fallida)"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para actualizar el carrito"),
                        @ApiResponse(responseCode = "404", description = "Ítem no encontrado")
        })
        @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO','CLIENTE')")
        @PutMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
        public ResponseEntity<EntityModel<Carrito>> actualizarCarrito(
                        @PathVariable Long id,
                        @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = Carrito.class), examples = @ExampleObject(value = EJEMPLO_CARRITO))) @Valid @RequestBody Carrito carrito) {
                Carrito existente = carritoService.findById(id);
                if (existente == null) {
                        return ResponseEntity.notFound().build();
                }
                carrito.setId(id);
                Carrito actualizado = carritoService.save(carrito);
                EntityModel<Carrito> model = EntityModel.of(actualizado,
                                linkTo(methodOn(CarritoController.class).obtenerCarritoPorId(id)).withSelfRel(),
                                linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("lista-carrito"));
                return ResponseEntity.ok(model);
        }

        @Operation(summary = "Eliminar producto del carrito", description = "Elimina un ítem del carrito según su ID")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Ítem eliminado del carrito exitosamente"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para eliminar ítems del carrito"),
                        @ApiResponse(responseCode = "404", description = "Ítem no encontrado")
        })
        @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO','CLIENTE')")
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminarProductoDelCarrito(@PathVariable Long id) {
                Carrito carrito = carritoService.findById(id);
                if (carrito == null) {
                        return ResponseEntity.notFound().build();
                }
                carritoService.deleteById(id);
                return ResponseEntity.noContent().build();
        }
}