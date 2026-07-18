package com.minimarket.service.impl;

import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.repository.InventarioRepository;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventarioServiceImplTest {

    @Mock
    private InventarioRepository inventarioRepository;

    @InjectMocks
    private InventarioServiceImpl inventarioService;

    private Inventario inventario;

    @BeforeEach
    void setUp() {
        Producto producto = new Producto();
        producto.setId(1L);

        inventario = new Inventario();
        inventario.setId(1L);
        inventario.setProducto(producto);
        inventario.setCantidad(50);
        inventario.setTipoMovimiento("Entrada");
        inventario.setFechaMovimiento(new Date());
    }

    @Test
    void findAll_debeRetornarTodosLosMovimientos() {
        when(inventarioRepository.findAll()).thenReturn(List.of(inventario));

        assertThat(inventarioService.findAll()).containsExactly(inventario);
    }

    @Test
    void findById_cuandoExiste_debeRetornarElMovimiento() {
        when(inventarioRepository.findById(1L)).thenReturn(Optional.of(inventario));

        assertThat(inventarioService.findById(1L)).isEqualTo(inventario);
    }

    @Test
    void findById_cuandoNoExiste_debeRetornarNull() {
        when(inventarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(inventarioService.findById(99L)).isNull();
    }

    @Test
    void save_debeDelegarEnElRepositorio() {
        when(inventarioRepository.save(inventario)).thenReturn(inventario);

        Inventario guardado = inventarioService.save(inventario);

        assertThat(guardado).isEqualTo(inventario);
        verify(inventarioRepository, times(1)).save(inventario);
    }

    @Test
    void deleteById_debeDelegarEnElRepositorio() {
        inventarioService.deleteById(1L);

        verify(inventarioRepository, times(1)).deleteById(eq(1L));
    }

    @Test
    void findByProductoId_debeDelegarEnElRepositorio() {
        when(inventarioRepository.findByProductoId(1L)).thenReturn(List.of(inventario));

        assertThat(inventarioService.findByProductoId(1L)).containsExactly(inventario);
    }
}