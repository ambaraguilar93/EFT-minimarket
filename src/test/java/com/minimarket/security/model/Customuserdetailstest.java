package com.minimarket.security.model;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class CustomUserDetailsTest {

    @Test
    void getAuthorities_debeAnteponerPrefijoRoleCuandoNoLoTiene() {
        Rol rolAdministrador = new Rol();
        rolAdministrador.setId(1L);
        rolAdministrador.setNombre("ADMINISTRADOR");

        Usuario usuario = new Usuario();
        usuario.setUsername("admin");
        usuario.setPassword("hash");
        usuario.setRoles(Set.of(rolAdministrador));

        CustomUserDetails userDetails = new CustomUserDetails(usuario);

        Set<String> authorities = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        assertThat(authorities).containsExactly("ROLE_ADMINISTRADOR");
    }

    @Test
    void getAuthorities_noDebeDuplicarPrefijoSiYaLoTiene() {
        Rol rolConPrefijo = new Rol();
        rolConPrefijo.setId(2L);
        rolConPrefijo.setNombre("ROLE_EMPLEADO");

        Usuario usuario = new Usuario();
        usuario.setUsername("empleado1");
        usuario.setPassword("hash");
        usuario.setRoles(Set.of(rolConPrefijo));

        CustomUserDetails userDetails = new CustomUserDetails(usuario);

        Set<String> authorities = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        assertThat(authorities).containsExactly("ROLE_EMPLEADO");
    }

    @Test
    void metodosDeEstadoDeCuenta_debenSerSiempreTrue() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        usuario.setPassword("hash");
        usuario.setRoles(Set.of());

        CustomUserDetails userDetails = new CustomUserDetails(usuario);

        assertThat(userDetails.isAccountNonExpired()).isTrue();
        assertThat(userDetails.isAccountNonLocked()).isTrue();
        assertThat(userDetails.isCredentialsNonExpired()).isTrue();
        assertThat(userDetails.isEnabled()).isTrue();
        assertThat(userDetails.getUsername()).isEqualTo("cliente1");
        assertThat(userDetails.getPassword()).isEqualTo("hash");
    }
}