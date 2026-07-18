package com.minimarket.service.impl;

import com.minimarket.entity.Categoria;
import com.minimarket.repository.CategoriaRepository;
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
class CategoriaServiceImplTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaServiceImpl categoriaService;

    private Categoria categoria;

    @BeforeEach
    void setUp() {
        categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Lácteos");
    }

    @Test
    void findAll_debeRetornarTodasLasCategorias() {
        when(categoriaRepository.findAll()).thenReturn(List.of(categoria));

        List<Categoria> resultado = categoriaService.findAll();

        assertThat(resultado).containsExactly(categoria);
    }

    @Test
    void findById_cuandoExiste_debeRetornarLaCategoria() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));

        Categoria resultado = categoriaService.findById(1L);

        assertThat(resultado).isEqualTo(categoria);
    }

    @Test
    void findById_cuandoNoExiste_debeRetornarNull() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(categoriaService.findById(99L)).isNull();
    }

    @Test
    void save_debeDelegarEnElRepositorioYRetornarElGuardado() {
        when(categoriaRepository.save(categoria)).thenReturn(categoria);

        Categoria guardado = categoriaService.save(categoria);

        assertThat(guardado).isEqualTo(categoria);
        verify(categoriaRepository, times(1)).save(categoria);
    }

    @Test
    void deleteById_debeDelegarEnElRepositorio() {
        categoriaService.deleteById(1L);

        verify(categoriaRepository, times(1)).deleteById(eq(1L));
    }
}