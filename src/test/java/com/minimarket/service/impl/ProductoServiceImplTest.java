package com.minimarket.service.impl;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.repository.ProductoRepository;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    private Categoria categoria;
    private Producto producto;

    @BeforeEach
    void setUp() {
        categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Lácteos");

        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Leche entera 1L");
        producto.setPrecio(990.0);
        producto.setStock(100);
        producto.setCategoria(categoria);
    }

    @Test
    void findAll_debeRetornarTodosLosProductos() {
        when(productoRepository.findAll()).thenReturn(List.of(producto));

        List<Producto> resultado = productoService.findAll();

        assertThat(resultado).hasSize(1).containsExactly(producto);
        verify(productoRepository, times(1)).findAll();
    }

    @Test
    void findById_cuandoExiste_debeRetornarProducto() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        Producto resultado = productoService.findById(1L);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getNombre()).isEqualTo("Leche entera 1L");
    }

    @Test
    void findById_cuandoNoExiste_debeRetornarNull() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        Producto resultado = productoService.findById(99L);

        assertThat(resultado).isNull();
    }

    @Test
    void save_productoNuevoConCategoriaValida_debeGuardarConCategoriaAsociada() {
        Producto nuevo = new Producto();
        nuevo.setNombre("Yogurt natural");
        nuevo.setPrecio(650.0);
        nuevo.setStock(40);
        Categoria categoriaRef = new Categoria();
        categoriaRef.setId(1L);
        nuevo.setCategoria(categoriaRef);

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto guardado = productoService.save(nuevo);

        assertThat(guardado.getCategoria()).isEqualTo(categoria);
        verify(productoRepository, times(1)).save(nuevo);
    }

    @Test
    void save_productoNuevoConCategoriaInexistente_debeLanzarExcepcion() {
        Producto nuevo = new Producto();
        nuevo.setNombre("Producto sin categoría válida");
        Categoria categoriaRef = new Categoria();
        categoriaRef.setId(99L);
        nuevo.setCategoria(categoriaRef);

        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.save(nuevo))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Categoría no encontrada");

        verify(productoRepository, never()).save(any());
    }

    @Test
    void save_productoExistente_debeActualizarCamposYConservarId() {
        Producto cambios = new Producto();
        cambios.setId(1L);
        cambios.setNombre("Leche entera 1L (oferta)");
        cambios.setPrecio(850.0);
        cambios.setStock(80);
        cambios.setCategoria(categoria);

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto actualizado = productoService.save(cambios);

        assertThat(actualizado.getId()).isEqualTo(1L);
        assertThat(actualizado.getNombre()).isEqualTo("Leche entera 1L (oferta)");
        assertThat(actualizado.getPrecio()).isEqualTo(850.0);
        assertThat(actualizado.getStock()).isEqualTo(80);
    }

    @Test
    void save_productoConIdInexistente_debeLanzarExcepcion() {
        Producto cambios = new Producto();
        cambios.setId(99L);
        cambios.setNombre("No existe");

        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.save(cambios))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Producto no encontrado");
    }

    @Test
    void deleteById_debeDelegarEnElRepositorio() {
        productoService.deleteById(1L);

        verify(productoRepository, times(1)).deleteById(eq(1L));
    }

    @Test
    void findByCategoriaId_debeDelegarEnElRepositorio() {
        when(productoRepository.findByCategoriaId(1L)).thenReturn(List.of(producto));

        List<Producto> resultado = productoService.findByCategoriaId(1L);

        assertThat(resultado).containsExactly(producto);
    }
}