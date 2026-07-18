package com.minimarket.service.impl;

import com.minimarket.entity.Rol;
import com.minimarket.repository.RolRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RolServiceImplTest {

    @Mock
    private RolRepository rolRepository;

    @InjectMocks
    private RolServiceImpl rolService;

    @Test
    void findByNombre_cuandoExiste_debeRetornarElRol() {
        Rol rol = new Rol();
        rol.setId(1L);
        rol.setNombre("ADMINISTRADOR");
        when(rolRepository.findByNombre("ADMINISTRADOR")).thenReturn(Optional.of(rol));

        assertThat(rolService.findByNombre("ADMINISTRADOR")).contains(rol);
    }

    @Test
    void findByNombre_cuandoNoExiste_debeRetornarOptionalVacio() {
        when(rolRepository.findByNombre("INEXISTENTE")).thenReturn(Optional.empty());

        assertThat(rolService.findByNombre("INEXISTENTE")).isEmpty();
    }
}