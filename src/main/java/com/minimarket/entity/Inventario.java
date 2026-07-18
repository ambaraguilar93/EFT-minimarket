package com.minimarket.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.Date;

@Entity
@Schema(name = "Inventario", description = "Movimiento de stock (entrada o salida) asociado a un producto")
public class Inventario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único del movimiento", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "producto_id", nullable = false)
    @NotNull(message = "El producto del movimiento es obligatorio")
    @Schema(description = "Producto afectado por el movimiento de stock", required = true)
    private Producto producto;

    @Column(nullable = false)
    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    @Schema(description = "Cantidad de unidades del movimiento", example = "50", required = true)
    private Integer cantidad;

    @Column(nullable = false)
    @NotNull(message = "El tipo de movimiento es obligatorio")
    @Pattern(regexp = "Entrada|Salida", message = "El tipo de movimiento debe ser 'Entrada' o 'Salida'")
    @Schema(description = "Tipo de movimiento: 'Entrada' o 'Salida'", example = "Entrada", required = true)
    private String tipoMovimiento;

    @Column(nullable = false)
    @NotNull(message = "La fecha del movimiento es obligatoria")
    @Schema(description = "Fecha en que se registró el movimiento", example = "2026-07-08", required = true)
    private Date fechaMovimiento;

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public String getTipoMovimiento() {
        return tipoMovimiento;
    }

    public void setTipoMovimiento(String tipoMovimiento) {
        this.tipoMovimiento = tipoMovimiento;
    }

    public Date getFechaMovimiento() {
        return fechaMovimiento;
    }

    public void setFechaMovimiento(Date fechaMovimiento) {
        this.fechaMovimiento = fechaMovimiento;
    }
}