package com.minimarket.controller;

import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.service.VentaService;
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

import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VentaController.class)
@AutoConfigureMockMvc(addFilters = false)
class VentaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VentaService ventaService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsService userDetailsService;

    private Venta venta(Long id) {
        Usuario usuario = new Usuario();
        usuario.setId(3L);

        Venta venta = new Venta();
        venta.setId(id);
        venta.setUsuario(usuario);
        venta.setFecha(new Date());
        return venta;
    }

    @Test
    @WithMockUser
    void listarVentas_debeRetornar200() throws Exception {
        when(ventaService.findAll()).thenReturn(List.of(venta(1L)));

        mockMvc.perform(get("/api/ventas"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"id\":1")));
    }

    @Test
    @WithMockUser
    void obtenerVentaPorId_cuandoExiste_debeRetornar200() throws Exception {
        when(ventaService.findById(1L)).thenReturn(venta(1L));

        mockMvc.perform(get("/api/ventas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser
    void obtenerVentaPorId_cuandoNoExiste_debeRetornar404() throws Exception {
        when(ventaService.findById(99L)).thenReturn(null);

        mockMvc.perform(get("/api/ventas/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void guardarVenta_debeRetornar201ConLaVentaCreada() throws Exception {
        when(ventaService.save(any(Venta.class))).thenReturn(venta(1L));

        mockMvc.perform(post("/api/ventas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"usuario\":{\"id\":3},\"fecha\":\"2026-07-13\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }
}