package com.minimarket.controller;

import com.minimarket.entity.Producto;
import com.minimarket.security.filter.JwtAuthenticationFilter;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.handler.CustomAccessDeniedHandler;
import com.minimarket.security.handler.CustomAuthenticationEntryPoint;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.security.util.JwtUtil;
import com.minimarket.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifica, con el filtro de seguridad real cargado (SecurityConfig +
 * JwtAuthenticationFilter + handlers), que las anotaciones @PreAuthorize
 * agregadas a ProductoController respetan la matriz de roles:
 * ADMINISTRADOR, EMPLEADO, CLIENTE.
 *
 * Se usa @WithMockUser para simular un usuario ya autenticado con ciertas
 * authorities, sin necesidad de generar un JWT real.
 */
@WebMvcTest(ProductoController.class)
@Import({ SecurityConfig.class, JwtAuthenticationFilter.class, CustomAuthenticationEntryPoint.class,
        CustomAccessDeniedHandler.class })
class ProductoControllerAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductoService productoService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @MockBean
    private JwtUtil jwtUtil;

    private static final String PRODUCTO_JSON = "{"
            + "\"nombre\":\"Leche entera 1L\","
            + "\"precio\":990.0,"
            + "\"stock\":100,"
            + "\"categoria\":{\"id\":1}"
            + "}";

    @Test
    void listarProductos_sinToken_debeRetornar401() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = "ROLE_CLIENTE")
    void listarProductos_cliente_debeRetornar200() throws Exception {
        when(productoService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "ROLE_EMPLEADO")
    void listarProductos_empleado_debeRetornar200() throws Exception {
        when(productoService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "ROLE_ADMINISTRADOR")
    void crearProducto_administrador_debeRetornar201() throws Exception {
        when(productoService.save(any(Producto.class))).thenAnswer(inv -> {
            Producto producto = inv.getArgument(0);
            producto.setId(1L);
            return producto;
        });

        mockMvc.perform(post("/api/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(PRODUCTO_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(authorities = "ROLE_EMPLEADO")
    void crearProducto_empleado_debeRetornar403() throws Exception {
        mockMvc.perform(post("/api/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(PRODUCTO_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ROLE_CLIENTE")
    void crearProducto_cliente_debeRetornar403() throws Exception {
        mockMvc.perform(post("/api/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(PRODUCTO_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ROLE_CLIENTE")
    void eliminarProducto_cliente_debeRetornar403() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/productos/1"))
                .andExpect(status().isForbidden());
    }
}