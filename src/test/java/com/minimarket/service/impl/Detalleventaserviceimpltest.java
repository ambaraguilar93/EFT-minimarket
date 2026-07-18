package com.minimarket.service.impl;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Venta;
import com.minimarket.repository.DetalleVentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DetalleVentaServiceImplTest {

    @Mock
    private DetalleVentaRepository detalleVentaRepository;

    @InjectMocks
    private DetalleVentaServiceImpl detalleVentaService;

    private DetalleVenta detalleVenta;

    @BeforeEach
    void setUp() {
        Venta venta = new Venta();
        venta.setId(1L);
        Producto producto = new Producto();
        producto.setId(1L);

        detalleVenta = new DetalleVenta();
        detalleVenta.setId(1L);
        detalleVenta.setVenta(venta);
        detalleVenta.setProducto(producto);
        detalleVenta.setCantidad(2);
        detalleVenta.setPrecio(990.0);
    }

    @Test
    void findAll_debeRetornarTodosLosDetalles() {
        when(detalleVentaRepository.findAll()).thenReturn(List.of(detalleVenta));

        assertThat(detalleVentaService.findAll()).containsExactly(detalleVenta);
    }

    @Test
    void findById_cuandoExiste_debeRetornarElDetalle() {
        when(detalleVentaRepository.findById(1L)).thenReturn(Optional.of(detalleVenta));

        assertThat(detalleVentaService.findById(1L)).isEqualTo(detalleVenta);
    }

    @Test
    void findById_cuandoNoExiste_debeRetornarNull() {
        when(detalleVentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(detalleVentaService.findById(99L)).isNull();
    }

    @Test
    void save_debeDelegarEnElRepositorio() {
        when(detalleVentaRepository.save(detalleVenta)).thenReturn(detalleVenta);

        DetalleVenta guardado = detalleVentaService.save(detalleVenta);

        assertThat(guardado).isEqualTo(detalleVenta);
        verify(detalleVentaRepository, times(1)).save(detalleVenta);
    }

    @Test
    void deleteById_debeDelegarEnElRepositorio() {
        detalleVentaService.deleteById(1L);

        verify(detalleVentaRepository, times(1)).deleteById(eq(1L));
    }

    @Test
    void findByVentaId_debeDelegarEnElRepositorio() {
        when(detalleVentaRepository.findByVentaId(1L)).thenReturn(List.of(detalleVenta));

        assertThat(detalleVentaService.findByVentaId(1L)).containsExactly(detalleVenta);
    }
}