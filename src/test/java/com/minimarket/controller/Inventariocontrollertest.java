package com.minimarket.controller;

import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.service.InventarioService;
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

@WebMvcTest(InventarioController.class)
@AutoConfigureMockMvc(addFilters = false)
class InventarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InventarioService inventarioService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsService userDetailsService;

    private static final String INVENTARIO_JSON = "{"
            + "\"producto\":{\"id\":1},"
            + "\"cantidad\":50,"
            + "\"tipoMovimiento\":\"Entrada\","
            + "\"fechaMovimiento\":\"2026-07-13\""
            + "}";

    private Inventario nuevoMovimiento(Long id) {
        Producto producto = new Producto();
        producto.setId(1L);

        Inventario inventario = new Inventario();
        inventario.setId(id);
        inventario.setProducto(producto);
        inventario.setCantidad(50);
        inventario.setTipoMovimiento("Entrada");
        inventario.setFechaMovimiento(new Date());
        return inventario;
    }

    @Test
    @WithMockUser
    void listarMovimientos_debeRetornar200() throws Exception {
        when(inventarioService.findAll()).thenReturn(List.of(nuevoMovimiento(1L)));

        mockMvc.perform(get("/api/inventario"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"cantidad\":50")));
    }

    @Test
    @WithMockUser
    void obtenerMovimientoPorId_cuandoExiste_debeRetornar200() throws Exception {
        when(inventarioService.findById(1L)).thenReturn(nuevoMovimiento(1L));

        mockMvc.perform(get("/api/inventario/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipoMovimiento").value("Entrada"));
    }

    @Test
    @WithMockUser
    void obtenerMovimientoPorId_cuandoNoExiste_debeRetornar404() throws Exception {
        when(inventarioService.findById(99L)).thenReturn(null);

        mockMvc.perform(get("/api/inventario/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void registrarMovimiento_conDatosValidos_debeRetornar201() throws Exception {
        when(inventarioService.save(any(Inventario.class))).thenReturn(nuevoMovimiento(1L));

        mockMvc.perform(post("/api/inventario")
                .contentType(MediaType.APPLICATION_JSON)
                .content(INVENTARIO_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser
    void registrarMovimiento_sinTipoMovimiento_debeRetornar400() throws Exception {
        String sinTipo = "{\"producto\":{\"id\":1},\"cantidad\":50,\"fechaMovimiento\":\"2026-07-13\"}";

        mockMvc.perform(post("/api/inventario")
                .contentType(MediaType.APPLICATION_JSON)
                .content(sinTipo))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void actualizarMovimiento_cuandoExiste_debeRetornar200() throws Exception {
        when(inventarioService.findById(1L)).thenReturn(nuevoMovimiento(1L));
        when(inventarioService.save(any(Inventario.class))).thenReturn(nuevoMovimiento(1L));

        mockMvc.perform(put("/api/inventario/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(INVENTARIO_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void actualizarMovimiento_cuandoNoExiste_debeRetornar404() throws Exception {
        when(inventarioService.findById(99L)).thenReturn(null);

        mockMvc.perform(put("/api/inventario/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(INVENTARIO_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void eliminarMovimiento_cuandoExiste_debeRetornar204() throws Exception {
        when(inventarioService.findById(1L)).thenReturn(nuevoMovimiento(1L));

        mockMvc.perform(delete("/api/inventario/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void eliminarMovimiento_cuandoNoExiste_debeRetornar404() throws Exception {
        when(inventarioService.findById(99L)).thenReturn(null);

        mockMvc.perform(delete("/api/inventario/99"))
                .andExpect(status().isNotFound());
    }
}