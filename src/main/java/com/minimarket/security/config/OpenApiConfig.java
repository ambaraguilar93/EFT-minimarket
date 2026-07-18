package com.minimarket.security.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración central de la documentación OpenAPI/Swagger
 * para el backend de Minimarket Plus.
 *
 * La autenticación es mediante JWT (Bearer token)
 * Swagger UI muestra un botón "Authorize" donde se
 * pega el token obtenido en POST /auth/login.
 */
@Configuration
public class OpenApiConfig {

        @Bean
        public OpenAPI minimarketOpenAPI() {
                final String securitySchemeName = "bearerAuth";

                return new OpenAPI()
                                .info(new Info()
                                                .title("Minimarket Plus API")
                                                .description("Documentación técnica de los microservicios de Minimarket Plus: "
                                                                + "gestión de productos, carritos, inventario, ventas y usuarios. "
                                                                + "Autenticación mediante JWT: obtén un token en POST /auth/login "
                                                                + "y pégalo en el botón 'Authorize' con el formato 'Bearer {token}'.")
                                                .version("v1.0")
                                                .contact(new Contact()
                                                                .name("Equipo de Desarrollo Minimarket Plus")
                                                                .email("soporte@minimarketplus.com"))
                                                .license(new License()
                                                                .name("Uso académico")))
                                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                                .components(new Components()
                                                .addSecuritySchemes(securitySchemeName,
                                                                new SecurityScheme()
                                                                                .name(securitySchemeName)
                                                                                .type(SecurityScheme.Type.HTTP)
                                                                                .scheme("bearer")
                                                                                .bearerFormat("JWT")
                                                                                .description("Autenticación JWT. Inicia sesión en POST /auth/login "
                                                                                                + "para obtener el token y pégalo aquí (solo el token, "
                                                                                                + "Swagger agrega el prefijo 'Bearer' automáticamente).")));
        }
}
