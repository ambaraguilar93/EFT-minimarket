package com.minimarket.service.impl;

import com.minimarket.entity.Usuario;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("admin");
        usuario.setPassword("hash-encriptado");
    }

    @Test
    void findAll_debeRetornarTodosLosUsuarios() {
        when(usuarioRepository.findAll()).thenReturn(List.of(usuario));

        assertThat(usuarioService.findAll()).containsExactly(usuario);
    }

    @Test
    void findById_cuandoExiste_debeRetornarElUsuario() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        assertThat(usuarioService.findById(1L)).contains(usuario);
    }

    @Test
    void findById_cuandoNoExiste_debeRetornarOptionalVacio() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(usuarioService.findById(99L)).isEmpty();
    }

    @Test
    void findByUsername_cuandoExiste_debeRetornarElUsuario() {
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuario));

        assertThat(usuarioService.findByUsername("admin")).contains(usuario);
    }

    @Test
    void findByUsername_cuandoNoExiste_debeRetornarOptionalVacio() {
        when(usuarioRepository.findByUsername("desconocido")).thenReturn(Optional.empty());

        assertThat(usuarioService.findByUsername("desconocido")).isEmpty();
    }

    @Test
    void save_debeDelegarEnElRepositorio() {
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        Usuario guardado = usuarioService.save(usuario);

        assertThat(guardado).isEqualTo(usuario);
        verify(usuarioRepository, times(1)).save(usuario);
    }

    @Test
    void deleteById_debeDelegarEnElRepositorio() {
        usuarioService.deleteById(1L);

        verify(usuarioRepository, times(1)).deleteById(eq(1L));
    }
}