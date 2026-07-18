package com.minimarket.controller;

import com.minimarket.entity.Inventario;
import com.minimarket.service.InventarioService;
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
@RequestMapping("/api/inventario")
@Tag(name = "Inventario", description = "Registro y consulta de movimientos de stock del Minimarket")
public class InventarioController {

        @Autowired
        private InventarioService inventarioService;

        private static final String EJEMPLO_INVENTARIO = "{\n"
                        + "  \"producto\": { \"id\": 1 },\n"
                        + "  \"cantidad\": 50,\n"
                        + "  \"tipoMovimiento\": \"Entrada\",\n"
                        + "  \"fechaMovimiento\": \"2026-07-10\"\n"
                        + "}";

        @Operation(summary = "Listar movimientos de inventario", description = "Retorna todos los movimientos de entrada y salida de stock registrados")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Lista de movimientos obtenida exitosamente"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para acceder a este recurso")
        })
        @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
        @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
        public CollectionModel<EntityModel<Inventario>> listarMovimientosDeInventario() {
                List<EntityModel<Inventario>> movimientos = inventarioService.findAll().stream()
                                .map(inv -> EntityModel.of(inv,
                                                linkTo(methodOn(InventarioController.class)
                                                                .obtenerMovimientoPorId(inv.getId())).withSelfRel(),
                                                linkTo(methodOn(InventarioController.class)
                                                                .listarMovimientosDeInventario())
                                                                .withRel("lista-inventario")))
                                .collect(Collectors.toList());

                return CollectionModel.of(movimientos,
                                linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario())
                                                .withSelfRel());
        }

        @Operation(summary = "Obtener movimiento de inventario por ID", description = "Retorna un movimiento de stock específico según su identificador")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Movimiento encontrado"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para acceder a este recurso"),
                        @ApiResponse(responseCode = "404", description = "Movimiento no encontrado")
        })
        @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
        @GetMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
        public ResponseEntity<EntityModel<Inventario>> obtenerMovimientoPorId(@PathVariable Long id) {
                Inventario inventario = inventarioService.findById(id);
                if (inventario == null) {
                        return ResponseEntity.notFound().build();
                }
                EntityModel<Inventario> model = EntityModel.of(inventario,
                                linkTo(methodOn(InventarioController.class).obtenerMovimientoPorId(id)).withSelfRel(),
                                linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario())
                                                .withRel("lista-inventario"),
                                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(
                                                inventario.getProducto() != null ? inventario.getProducto().getId()
                                                                : 0L))
                                                .withRel("producto"));
                return ResponseEntity.ok(model);
        }

        @Operation(summary = "Registrar movimiento de inventario", description = "Registra una entrada o salida de stock para un producto")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Movimiento registrado exitosamente"),
                        @ApiResponse(responseCode = "400", description = "Datos del movimiento inválidos (validación fallida)"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para registrar movimientos")
        })
        @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
        @PostMapping(produces = MediaTypes.HAL_JSON_VALUE)
        public ResponseEntity<EntityModel<Inventario>> registrarMovimiento(
                        @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = Inventario.class), examples = @ExampleObject(value = EJEMPLO_INVENTARIO))) @Valid @RequestBody Inventario inventario) {
                Inventario guardado = inventarioService.save(inventario);
                EntityModel<Inventario> model = EntityModel.of(guardado,
                                linkTo(methodOn(InventarioController.class).obtenerMovimientoPorId(guardado.getId()))
                                                .withSelfRel(),
                                linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario())
                                                .withRel("lista-inventario"));
                return ResponseEntity.status(HttpStatus.CREATED).body(model);
        }

        @Operation(summary = "Actualizar movimiento de inventario", description = "Modifica los datos de un movimiento de stock existente")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Movimiento actualizado exitosamente"),
                        @ApiResponse(responseCode = "400", description = "Datos del movimiento inválidos (validación fallida)"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para actualizar movimientos"),
                        @ApiResponse(responseCode = "404", description = "Movimiento no encontrado")
        })
        @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
        @PutMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
        public ResponseEntity<EntityModel<Inventario>> actualizarMovimiento(
                        @PathVariable Long id,
                        @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = Inventario.class), examples = @ExampleObject(value = EJEMPLO_INVENTARIO))) @Valid @RequestBody Inventario inventario) {
                Inventario existente = inventarioService.findById(id);
                if (existente == null) {
                        return ResponseEntity.notFound().build();
                }
                inventario.setId(id);
                Inventario actualizado = inventarioService.save(inventario);
                EntityModel<Inventario> model = EntityModel.of(actualizado,
                                linkTo(methodOn(InventarioController.class).obtenerMovimientoPorId(id)).withSelfRel(),
                                linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario())
                                                .withRel("lista-inventario"));
                return ResponseEntity.ok(model);
        }

        @Operation(summary = "Eliminar movimiento de inventario", description = "Elimina un movimiento de stock según su ID")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Movimiento eliminado exitosamente"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para eliminar movimientos"),
                        @ApiResponse(responseCode = "404", description = "Movimiento no encontrado")
        })
        @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminarMovimiento(@PathVariable Long id) {
                Inventario inventario = inventarioService.findById(id);
                if (inventario == null) {
                        return ResponseEntity.notFound().build();
                }
                inventarioService.deleteById(id);
                return ResponseEntity.noContent().build();
        }
}