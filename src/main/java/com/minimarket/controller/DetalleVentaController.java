package com.minimarket.controller;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.service.DetalleVentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@RequestMapping("/api/detalle-ventas")
@Tag(name = "Detalle de venta", description = "Gestión de las líneas de producto asociadas a cada venta")
public class DetalleVentaController {

    @Autowired
    private DetalleVentaService detalleVentaService;

    private static final String EJEMPLO_DETALLE = "{\n"
            + "  \"venta\": { \"id\": 1 },\n"
            + "  \"producto\": { \"id\": 1 },\n"
            + "  \"cantidad\": 2,\n"
            + "  \"precio\": 990.0\n"
            + "}";

    @Operation(summary = "Listar detalles de venta", description = "Retorna todas las líneas de detalle de venta registradas")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de detalles obtenida exitosamente"),
            @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
            @ApiResponse(responseCode = "403", description = "No tiene permisos para acceder a este recurso")
    })
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public CollectionModel<EntityModel<DetalleVenta>> listarDetalleVentas() {
        List<EntityModel<DetalleVenta>> detalles = detalleVentaService.findAll().stream()
                .map(detalle -> EntityModel.of(detalle,
                        linkTo(methodOn(DetalleVentaController.class)
                                .obtenerDetalleVentaPorId(detalle.getId())).withSelfRel(),
                        linkTo(methodOn(DetalleVentaController.class).listarDetalleVentas())
                                .withRel("lista-detalle-ventas")))
                .collect(Collectors.toList());

        return CollectionModel.of(detalles,
                linkTo(methodOn(DetalleVentaController.class).listarDetalleVentas()).withSelfRel());
    }

    @Operation(summary = "Obtener detalle de venta por ID", description = "Retorna una línea de detalle de venta específica según su identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Detalle de venta encontrado"),
            @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
            @ApiResponse(responseCode = "403", description = "No tiene permisos para acceder a este recurso"),
            @ApiResponse(responseCode = "404", description = "Detalle de venta no encontrado")
    })
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @GetMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<DetalleVenta>> obtenerDetalleVentaPorId(@PathVariable Long id) {
        DetalleVenta detalleVenta = detalleVentaService.findById(id);
        if (detalleVenta == null) {
            return ResponseEntity.notFound().build();
        }
        EntityModel<DetalleVenta> model = EntityModel.of(detalleVenta,
                linkTo(methodOn(DetalleVentaController.class).obtenerDetalleVentaPorId(id))
                        .withSelfRel(),
                linkTo(methodOn(DetalleVentaController.class).listarDetalleVentas())
                        .withRel("lista-detalle-ventas"),
                linkTo(methodOn(VentaController.class).obtenerVentaPorId(
                        detalleVenta.getVenta() != null ? detalleVenta.getVenta().getId() : 0L))
                        .withRel("venta"));
        return ResponseEntity.ok(model);
    }

    @Operation(summary = "Crear detalle de venta", description = "Registra una nueva línea de producto dentro de una venta")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Detalle de venta creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos del detalle inválidos"),
            @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
            @ApiResponse(responseCode = "403", description = "No tiene permisos para crear detalles de venta")
    })
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @PostMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<DetalleVenta>> guardarDetalleVenta(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = DetalleVenta.class), examples = @ExampleObject(value = EJEMPLO_DETALLE))) @RequestBody DetalleVenta detalleVenta) {
        DetalleVenta guardado = detalleVentaService.save(detalleVenta);
        EntityModel<DetalleVenta> model = EntityModel.of(guardado,
                linkTo(methodOn(DetalleVentaController.class).obtenerDetalleVentaPorId(guardado.getId()))
                        .withSelfRel(),
                linkTo(methodOn(DetalleVentaController.class).listarDetalleVentas())
                        .withRel("lista-detalle-ventas"));
        return ResponseEntity.status(HttpStatus.CREATED).body(model);
    }

    @Operation(summary = "Actualizar detalle de venta", description = "Modifica los datos de una línea de detalle de venta existente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Detalle de venta actualizado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos del detalle inválidos"),
            @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
            @ApiResponse(responseCode = "403", description = "No tiene permisos para actualizar detalles de venta"),
            @ApiResponse(responseCode = "404", description = "Detalle de venta no encontrado")
    })
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @PutMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<DetalleVenta>> actualizarDetalleVenta(
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = DetalleVenta.class), examples = @ExampleObject(value = EJEMPLO_DETALLE))) @RequestBody DetalleVenta detalleVenta) {
        DetalleVenta existente = detalleVentaService.findById(id);
        if (existente == null) {
            return ResponseEntity.notFound().build();
        }
        detalleVenta.setId(id);
        DetalleVenta actualizado = detalleVentaService.save(detalleVenta);
        EntityModel<DetalleVenta> model = EntityModel.of(actualizado,
                linkTo(methodOn(DetalleVentaController.class).obtenerDetalleVentaPorId(id))
                        .withSelfRel(),
                linkTo(methodOn(DetalleVentaController.class).listarDetalleVentas())
                        .withRel("lista-detalle-ventas"));
        return ResponseEntity.ok(model);
    }

    @Operation(summary = "Eliminar detalle de venta", description = "Elimina una línea de detalle de venta según su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Detalle de venta eliminado exitosamente"),
            @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
            @ApiResponse(responseCode = "403", description = "No tiene permisos para eliminar detalles de venta"),
            @ApiResponse(responseCode = "404", description = "Detalle de venta no encontrado")
    })
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarDetalleVenta(@PathVariable Long id) {
        DetalleVenta detalleVenta = detalleVentaService.findById(id);
        if (detalleVenta == null) {
            return ResponseEntity.notFound().build();
        }
        detalleVentaService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}