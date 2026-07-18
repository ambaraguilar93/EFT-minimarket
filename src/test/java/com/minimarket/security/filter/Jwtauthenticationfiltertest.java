package com.minimarket.security.filter;

import com.minimarket.security.util.JwtUtil;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas de JwtAuthenticationFilter. La clase de test vive a propósito en el
 * mismo paquete (com.minimarket.security.filter) porque doFilterInternal es
 * protected: eso permite invocarlo directamente, sin necesidad de un
 * contexto Spring completo ni de MockMvc.
 *
 * Se limpia el SecurityContextHolder antes y después de cada test para que
 * ninguno quede "contaminado" por el estado de autenticación de otro.
 */
@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void limpiarContextoDespues() {
        SecurityContextHolder.clearContext();
    }

    private UserDetails userDetails(String username, String... roles) {
        return User.withUsername(username)
                .password("irrelevante")
                .authorities(roles)
                .build();
    }

    @Test
    void sinHeaderAuthorization_noDebeAutenticarYDebeContinuarLaCadena() throws Exception {
        when(request.getHeader("Authorization")).thenReturn(null);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain, times(1)).doFilter(request, response);
        verifyNoInteractions(jwtUtil, userDetailsService);
    }

    @Test
    void conHeaderSinPrefijoBearer_noDebeAutenticarYDebeContinuarLaCadena() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Token abc123");

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain, times(1)).doFilter(request, response);
        verifyNoInteractions(jwtUtil, userDetailsService);
    }

    @Test
    void conTokenValido_debeAutenticarAlUsuarioEnElSecurityContext() throws Exception {
        UserDetails user = userDetails("admin", "ROLE_ADMINISTRADOR");
        when(request.getHeader("Authorization")).thenReturn("Bearer token-valido");
        when(jwtUtil.extractUsername("token-valido")).thenReturn("admin");
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(user);
        when(jwtUtil.isTokenValid("token-valido", user)).thenReturn(true);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertThat(auth).isNotNull();
        assertThat(auth.getPrincipal()).isEqualTo(user);
        assertThat(auth).isInstanceOf(UsernamePasswordAuthenticationToken.class);
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void conTokenInvalido_isTokenValidFalse_noDebeAutenticar() throws Exception {
        UserDetails user = userDetails("cliente1", "ROLE_CLIENTE");
        when(request.getHeader("Authorization")).thenReturn("Bearer token-de-otro-usuario");
        when(jwtUtil.extractUsername("token-de-otro-usuario")).thenReturn("cliente1");
        when(userDetailsService.loadUserByUsername("cliente1")).thenReturn(user);
        when(jwtUtil.isTokenValid("token-de-otro-usuario", user)).thenReturn(false);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void conTokenExpirado_debeLimpiarContextoYContinuarSinLanzarExcepcion() throws Exception {
        UserDetails previo = userDetails("admin", "ROLE_ADMINISTRADOR");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(previo, null, previo.getAuthorities()));

        when(request.getHeader("Authorization")).thenReturn("Bearer token-expirado");
        when(jwtUtil.extractUsername("token-expirado")).thenThrow(new JwtException("Token expirado"));

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain, times(1)).doFilter(request, response);
        verifyNoInteractions(userDetailsService);
    }

    @Test
    void conUsuarioDelTokenYaNoExistente_debeLimpiarContextoYContinuarSinLanzarExcepcion() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Bearer token-usuario-eliminado");
        when(jwtUtil.extractUsername("token-usuario-eliminado")).thenReturn("usuario-eliminado");
        when(userDetailsService.loadUserByUsername("usuario-eliminado"))
                .thenThrow(new UsernameNotFoundException("Usuario no encontrado: usuario-eliminado"));

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void siYaHayAutenticacionEnElContexto_noDebeSobrescribirla() throws Exception {
        UserDetails yaAutenticado = userDetails("empleado1", "ROLE_EMPLEADO");
        Authentication existente = new UsernamePasswordAuthenticationToken(
                yaAutenticado, null, yaAutenticado.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(existente);

        when(request.getHeader("Authorization")).thenReturn("Bearer token-valido");
        when(jwtUtil.extractUsername("token-valido")).thenReturn("empleado1");

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isEqualTo(existente);
        verify(userDetailsService, never()).loadUserByUsername(any());
        verify(filterChain, times(1)).doFilter(request, response);
    }
}