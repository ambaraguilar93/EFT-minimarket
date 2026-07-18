package com.minimarket.security.util;

import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    private static final String SECRETO_TEST = "clave-de-prueba-para-jwt-minimarket-plus-suficientemente-larga-2026";

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", SECRETO_TEST);
        ReflectionTestUtils.setField(jwtUtil, "expirationMs", 3600000L);
    }

    private UserDetails userDetails(String username, String... roles) {
        return User.withUsername(username)
                .password("irrelevante")
                .authorities(roles)
                .build();
    }

    @Test
    void generateToken_debeIncluirElUsernameComoSubject() {
        UserDetails user = userDetails("admin", "ROLE_ADMINISTRADOR");

        String token = jwtUtil.generateToken(user);

        assertThat(token).isNotBlank();
        assertThat(jwtUtil.extractUsername(token)).isEqualTo("admin");
    }

    @Test
    void isTokenValid_conElMismoUsuarioYNoExpirado_debeSerTrue() {
        UserDetails user = userDetails("cliente1", "ROLE_CLIENTE");

        String token = jwtUtil.generateToken(user);

        assertThat(jwtUtil.isTokenValid(token, user)).isTrue();
    }

    @Test
    void isTokenValid_conUsuarioDistinto_debeSerFalse() {
        UserDetails generador = userDetails("empleado1", "ROLE_EMPLEADO");
        UserDetails otro = userDetails("cliente1", "ROLE_CLIENTE");

        String token = jwtUtil.generateToken(generador);

        assertThat(jwtUtil.isTokenValid(token, otro)).isFalse();
    }

    @Test
    void token_yaExpirado_debeLanzarExcepcionAlValidarlo() {
        ReflectionTestUtils.setField(jwtUtil, "expirationMs", -1000L);
        UserDetails user = userDetails("admin", "ROLE_ADMINISTRADOR");

        String tokenExpirado = jwtUtil.generateToken(user);

        assertThatThrownBy(() -> jwtUtil.isTokenValid(tokenExpirado, user))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void extractExpiration_debeSerPosteriorAAhoraParaUnTokenRecienGenerado() {
        UserDetails user = userDetails("admin", "ROLE_ADMINISTRADOR");

        String token = jwtUtil.generateToken(user);

        assertThat(jwtUtil.extractExpiration(token)).isAfter(new java.util.Date());
    }
}