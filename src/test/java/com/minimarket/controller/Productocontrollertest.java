package com.minimarket.controller;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.service.ProductoService;
import com.minimarket.security.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Complementa a ProductoControllerAuthorizationTest: aquí el foco es la
 * lógica de negocio (200/404/400), no los roles, así que no se importa
 * SecurityConfig y se usa @WithMockUser genérico.
 */
@WebMvcTest(ProductoController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductoService productoService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsService userDetailsService;

    private Producto producto(Long id) {
        Categoria categoria = new Categoria();
        categoria.setId(1L);

        Producto producto = new Producto();
        producto.setId(id);
        producto.setNombre("Leche entera 1L");
        producto.setPrecio(990.0);
        producto.setStock(100);
        producto.setCategoria(categoria);
        return producto;
    }

    @Test
    @WithMockUser
    void obtenerProductoPorId_cuandoExiste_debeRetornar200() throws Exception {
        when(productoService.findById(1L)).thenReturn(producto(1L));

        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Leche entera 1L"));
    }

    @Test
    @WithMockUser
    void obtenerProductoPorId_cuandoNoExiste_debeRetornar404() throws Exception {
        when(productoService.findById(99L)).thenReturn(null);

        mockMvc.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void guardarProducto_sinNombre_debeRetornar400() throws Exception {
        String invalido = "{\"precio\":990.0,\"stock\":100,\"categoria\":{\"id\":1}}";

        mockMvc.perform(post("/api/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalido))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void guardarProducto_conPrecioNegativo_debeRetornar400() throws Exception {
        String invalido = "{\"nombre\":\"Producto\",\"precio\":-5.0,\"stock\":10,\"categoria\":{\"id\":1}}";

        mockMvc.perform(post("/api/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalido))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void actualizarProducto_cuandoNoExiste_debeRetornar404() throws Exception {
        when(productoService.findById(99L)).thenReturn(null);
        String body = "{\"nombre\":\"X\",\"precio\":100.0,\"stock\":1,\"categoria\":{\"id\":1}}";

        mockMvc.perform(put("/api/productos/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void actualizarProducto_cuandoExiste_debeRetornar200() throws Exception {
        when(productoService.findById(1L)).thenReturn(producto(1L));
        when(productoService.save(any(Producto.class))).thenReturn(producto(1L));
        String body = "{\"nombre\":\"Leche entera 1L (oferta)\",\"precio\":850.0,\"stock\":80,\"categoria\":{\"id\":1}}";

        mockMvc.perform(put("/api/productos/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void eliminarProducto_cuandoNoExiste_debeRetornar404() throws Exception {
        when(productoService.findById(99L)).thenReturn(null);

        mockMvc.perform(delete("/api/productos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void eliminarProducto_cuandoExiste_debeRetornar204() throws Exception {
        when(productoService.findById(1L)).thenReturn(producto(1L));

        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isNoContent());
    }
}