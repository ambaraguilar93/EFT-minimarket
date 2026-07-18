package com.minimarket.controller;

import com.minimarket.entity.Carrito;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.service.CarritoService;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CarritoController.class)
@AutoConfigureMockMvc(addFilters = false)
class CarritoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CarritoService carritoService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsService userDetailsService;

    private static final String CARRITO_JSON = "{"
            + "\"usuario\":{\"id\":3},"
            + "\"producto\":{\"id\":1},"
            + "\"cantidad\":2"
            + "}";

    private Carrito item(Long id) {
        Usuario usuario = new Usuario();
        usuario.setId(3L);
        Producto producto = new Producto();
        producto.setId(1L);

        Carrito carrito = new Carrito();
        carrito.setId(id);
        carrito.setUsuario(usuario);
        carrito.setProducto(producto);
        carrito.setCantidad(2);
        return carrito;
    }

    @Test
    @WithMockUser
    void listarCarrito_debeRetornar200() throws Exception {
        when(carritoService.findAll()).thenReturn(List.of(item(1L)));

        mockMvc.perform(get("/api/carrito"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"cantidad\":2")));
    }

    @Test
    @WithMockUser
    void obtenerCarritoPorId_cuandoExiste_debeRetornar200() throws Exception {
        when(carritoService.findById(1L)).thenReturn(item(1L));

        mockMvc.perform(get("/api/carrito/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidad").value(2));
    }

    @Test
    @WithMockUser
    void obtenerCarritoPorId_cuandoNoExiste_debeRetornar404() throws Exception {
        when(carritoService.findById(99L)).thenReturn(null);

        mockMvc.perform(get("/api/carrito/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void agregarProductoAlCarrito_conDatosValidos_debeRetornar201() throws Exception {
        when(carritoService.save(any(Carrito.class))).thenReturn(item(1L));

        mockMvc.perform(post("/api/carrito")
                .contentType(MediaType.APPLICATION_JSON)
                .content(CARRITO_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser
    void agregarProductoAlCarrito_conCantidadCero_debeRetornar400() throws Exception {
        String cantidadInvalida = "{\"usuario\":{\"id\":3},\"producto\":{\"id\":1},\"cantidad\":0}";

        mockMvc.perform(post("/api/carrito")
                .contentType(MediaType.APPLICATION_JSON)
                .content(cantidadInvalida))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void actualizarCarrito_cuandoNoExiste_debeRetornar404() throws Exception {
        when(carritoService.findById(99L)).thenReturn(null);

        mockMvc.perform(put("/api/carrito/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(CARRITO_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void actualizarCarrito_cuandoExiste_debeRetornar200() throws Exception {
        when(carritoService.findById(1L)).thenReturn(item(1L));
        when(carritoService.save(any(Carrito.class))).thenReturn(item(1L));

        mockMvc.perform(put("/api/carrito/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(CARRITO_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void eliminarProductoDelCarrito_cuandoNoExiste_debeRetornar404() throws Exception {
        when(carritoService.findById(99L)).thenReturn(null);

        mockMvc.perform(delete("/api/carrito/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void eliminarProductoDelCarrito_cuandoExiste_debeRetornar204() throws Exception {
        when(carritoService.findById(1L)).thenReturn(item(1L));

        mockMvc.perform(delete("/api/carrito/1"))
                .andExpect(status().isNoContent());
    }
}