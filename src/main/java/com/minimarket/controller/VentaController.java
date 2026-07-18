package com.minimarket.controller;

import com.minimarket.entity.Venta;
import com.minimarket.service.VentaService;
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
@RequestMapping("/api/ventas")
@Tag(name = "Ventas", description = "Registro y consulta de ventas realizadas en el Minimarket")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    private static final String EJEMPLO_VENTA = "{\n"
            + "  \"usuario\": { \"id\": 1 },\n"
            + "  \"fecha\": \"2026-07-13\"\n"
            + "}";

    @Operation(summary = "Listar todas las ventas", description = "Retorna el historial completo de ventas registradas")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de ventas obtenida exitosamente"),
            @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
            @ApiResponse(responseCode = "403", description = "No tiene permisos para acceder a este recurso")
    })
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public CollectionModel<EntityModel<Venta>> listarVentas() {
        List<EntityModel<Venta>> ventas = ventaService.findAll().stream()
                .map(venta -> EntityModel.of(venta,
                        linkTo(methodOn(VentaController.class)
                                .obtenerVentaPorId(venta.getId())).withSelfRel(),
                        linkTo(methodOn(VentaController.class).listarVentas())
                                .withRel("lista-ventas")))
                .collect(Collectors.toList());

        return CollectionModel.of(ventas,
                linkTo(methodOn(VentaController.class).listarVentas()).withSelfRel());
    }

    @Operation(summary = "Obtener venta por ID", description = "Retorna una venta específica según su identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venta encontrada"),
            @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
            @ApiResponse(responseCode = "403", description = "No tiene permisos para acceder a este recurso"),
            @ApiResponse(responseCode = "404", description = "Venta no encontrada")
    })
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @GetMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(@PathVariable Long id) {
        Venta venta = ventaService.findById(id);
        if (venta == null) {
            return ResponseEntity.notFound().build();
        }
        EntityModel<Venta> model = EntityModel.of(venta,
                linkTo(methodOn(VentaController.class).obtenerVentaPorId(id)).withSelfRel(),
                linkTo(methodOn(VentaController.class).listarVentas()).withRel("lista-ventas"),
                linkTo(methodOn(DetalleVentaController.class).listarDetalleVentas())
                        .withRel("detalle-ventas"));
        return ResponseEntity.ok(model);
    }

    @Operation(summary = "Registrar una venta", description = "Registra una nueva venta asociada a un usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Venta registrada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de la venta inválidos"),
            @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
            @ApiResponse(responseCode = "403", description = "No tiene permisos para registrar ventas")
    })
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @PostMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<Venta>> guardarVenta(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = Venta.class), examples = @ExampleObject(value = EJEMPLO_VENTA))) @RequestBody Venta venta) {
        Venta guardada = ventaService.save(venta);
        EntityModel<Venta> model = EntityModel.of(guardada,
                linkTo(methodOn(VentaController.class).obtenerVentaPorId(guardada.getId()))
                        .withSelfRel(),
                linkTo(methodOn(VentaController.class).listarVentas()).withRel("lista-ventas"));
        return ResponseEntity.status(HttpStatus.CREATED).body(model);
    }
}