package com.minimarket.service.impl;

import com.minimarket.entity.Carrito;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.CarritoRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarritoServiceImplTest {

    @Mock
    private CarritoRepository carritoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private CarritoServiceImpl carritoService;

    private Usuario usuario;
    private Producto producto;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(3L);
        usuario.setUsername("cliente1");

        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Leche entera 1L");
    }

    @Test
    void save_itemNuevoConUsuarioYProductoValidos_debeAsociarlosYGuardar() {
        Carrito nuevo = new Carrito();
        Usuario usuarioRef = new Usuario();
        usuarioRef.setId(3L);
        Producto productoRef = new Producto();
        productoRef.setId(1L);
        nuevo.setUsuario(usuarioRef);
        nuevo.setProducto(productoRef);
        nuevo.setCantidad(2);

        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(carritoRepository.save(any(Carrito.class))).thenAnswer(inv -> inv.getArgument(0));

        Carrito guardado = carritoService.save(nuevo);

        assertThat(guardado.getUsuario()).isEqualTo(usuario);
        assertThat(guardado.getProducto()).isEqualTo(producto);
        assertThat(guardado.getCantidad()).isEqualTo(2);
    }

    @Test
    void save_conUsuarioInexistente_debeLanzarExcepcion() {
        Carrito nuevo = new Carrito();
        Usuario usuarioRef = new Usuario();
        usuarioRef.setId(99L);
        nuevo.setUsuario(usuarioRef);
        nuevo.setCantidad(1);

        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> carritoService.save(nuevo))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Usuario no encontrado");

        verify(carritoRepository, never()).save(any());
    }

    @Test
    void save_conProductoInexistente_debeLanzarExcepcion() {
        Carrito nuevo = new Carrito();
        Usuario usuarioRef = new Usuario();
        usuarioRef.setId(3L);
        Producto productoRef = new Producto();
        productoRef.setId(99L);
        nuevo.setUsuario(usuarioRef);
        nuevo.setProducto(productoRef);
        nuevo.setCantidad(1);

        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> carritoService.save(nuevo))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Producto no encontrado");
    }

    @Test
    void save_itemExistente_debeActualizarCantidad() {
        Carrito existente = new Carrito();
        existente.setId(10L);
        existente.setUsuario(usuario);
        existente.setProducto(producto);
        existente.setCantidad(1);

        Carrito cambios = new Carrito();
        cambios.setId(10L);
        cambios.setCantidad(5);

        when(carritoRepository.findById(10L)).thenReturn(Optional.of(existente));
        when(carritoRepository.save(any(Carrito.class))).thenAnswer(inv -> inv.getArgument(0));

        Carrito actualizado = carritoService.save(cambios);

        assertThat(actualizado.getCantidad()).isEqualTo(5);
        assertThat(actualizado.getId()).isEqualTo(10L);
    }

    @Test
    void findAll_debeRetornarTodosLosItems() {
        Carrito item = new Carrito();
        item.setId(1L);
        when(carritoRepository.findAll()).thenReturn(List.of(item));

        assertThat(carritoService.findAll()).containsExactly(item);
    }

    @Test
    void findById_cuandoNoExiste_debeRetornarNull() {
        when(carritoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(carritoService.findById(99L)).isNull();
    }

    @Test
    void deleteById_debeDelegarEnElRepositorio() {
        carritoService.deleteById(10L);

        verify(carritoRepository, times(1)).deleteById(10L);
    }

    @Test
    void findByUsuarioId_debeDelegarEnElRepositorio() {
        Carrito item = new Carrito();
        item.setId(1L);
        when(carritoRepository.findByUsuarioId(3L)).thenReturn(List.of(item));

        assertThat(carritoService.findByUsuarioId(3L)).containsExactly(item);
    }
}