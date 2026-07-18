package com.minimarket.security.model;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Petición de login: credenciales que el cliente envía a
 * POST /auth/login para obtener un token JWT.
 */
@Schema(name = "LoginRequest", description = "Credenciales para autenticarse y obtener un token JWT")
public class LoginRequest {

    @Schema(description = "Nombre de usuario", example = "admin", required = true)
    private String username;

    @Schema(description = "Contraseña", example = "test1234", required = true)
    private String password;

    public LoginRequest() {
    }

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
