package com.minimarket.security.model;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Respuesta de un login exitoso: el token JWT que el cliente debe enviar en
 * el header {@code Authorization: Bearer <token>} en las siguientes peticiones.
 */
@Schema(name = "LoginResponse", description = "Token JWT emitido tras un login exitoso")
public class LoginResponse {

    @Schema(description = "Token JWT a usar como 'Authorization: Bearer {token}'")
    private String token;

    @Schema(description = "Tipo de token", example = "Bearer")
    private final String tipo = "Bearer";

    public LoginResponse(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTipo() {
        return tipo;
    }
}
