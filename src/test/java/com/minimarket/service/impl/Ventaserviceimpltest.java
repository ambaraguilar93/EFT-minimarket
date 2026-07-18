package com.minimarket.service.impl;

import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.repository.VentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaServiceImplTest {

    @Mock
    private VentaRepository ventaRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    private Venta venta;

    @BeforeEach
    void setUp() {
        Usuario usuario = new Usuario();
        usuario.setId(3L);

        venta = new Venta();
        venta.setId(1L);
        venta.setUsuario(usuario);
        venta.setFecha(new Date());
    }

    @Test
    void findAll_debeRetornarTodasLasVentas() {
        when(ventaRepository.findAll()).thenReturn(List.of(venta));

        assertThat(ventaService.findAll()).containsExactly(venta);
    }

    @Test
    void findById_cuandoExiste_debeRetornarLaVenta() {
        when(ventaRepository.findById(1L)).thenReturn(Optional.of(venta));

        assertThat(ventaService.findById(1L)).isEqualTo(venta);
    }

    @Test
    void findById_cuandoNoExiste_debeRetornarNull() {
        when(ventaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(ventaService.findById(99L)).isNull();
    }

    @Test
    void save_debeDelegarEnElRepositorio() {
        when(ventaRepository.save(venta)).thenReturn(venta);

        Venta guardada = ventaService.save(venta);

        assertThat(guardada).isEqualTo(venta);
        verify(ventaRepository, times(1)).save(venta);
    }

    @Test
    void findByUsuarioId_debeDelegarEnElRepositorio() {
        when(ventaRepository.findByUsuarioId(3L)).thenReturn(List.of(venta));

        assertThat(ventaService.findByUsuarioId(3L)).containsExactly(venta);
    }
}