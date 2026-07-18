package com.minimarket.controller;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Venta;
import com.minimarket.service.DetalleVentaService;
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

@WebMvcTest(DetalleVentaController.class)
@AutoConfigureMockMvc(addFilters = false)
class DetalleVentaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DetalleVentaService detalleVentaService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsService userDetailsService;

    private static final String DETALLE_JSON = "{"
            + "\"venta\":{\"id\":1},"
            + "\"producto\":{\"id\":1},"
            + "\"cantidad\":2,"
            + "\"precio\":990.0"
            + "}";

    private DetalleVenta detalle(Long id) {
        Venta venta = new Venta();
        venta.setId(1L);
        Producto producto = new Producto();
        producto.setId(1L);

        DetalleVenta detalle = new DetalleVenta();
        detalle.setId(id);
        detalle.setVenta(venta);
        detalle.setProducto(producto);
        detalle.setCantidad(2);
        detalle.setPrecio(990.0);
        return detalle;
    }

    @Test
    @WithMockUser
    void listarDetalleVentas_debeRetornar200() throws Exception {
        when(detalleVentaService.findAll()).thenReturn(List.of(detalle(1L)));

        mockMvc.perform(get("/api/detalle-ventas"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"cantidad\":2")));
    }

    @Test
    @WithMockUser
    void obtenerDetalleVentaPorId_cuandoExiste_debeRetornar200() throws Exception {
        when(detalleVentaService.findById(1L)).thenReturn(detalle(1L));

        mockMvc.perform(get("/api/detalle-ventas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(990.0));
    }

    @Test
    @WithMockUser
    void obtenerDetalleVentaPorId_cuandoNoExiste_debeRetornar404() throws Exception {
        when(detalleVentaService.findById(99L)).thenReturn(null);

        mockMvc.perform(get("/api/detalle-ventas/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void guardarDetalleVenta_debeRetornar201ConElDetalleCreado() throws Exception {
        when(detalleVentaService.save(any(DetalleVenta.class))).thenReturn(detalle(1L));

        mockMvc.perform(post("/api/detalle-ventas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(DETALLE_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cantidad").value(2));
    }

    @Test
    @WithMockUser
    void actualizarDetalleVenta_cuandoExiste_debeRetornar200() throws Exception {
        when(detalleVentaService.findById(1L)).thenReturn(detalle(1L));
        when(detalleVentaService.save(any(DetalleVenta.class))).thenReturn(detalle(1L));

        mockMvc.perform(put("/api/detalle-ventas/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(DETALLE_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void actualizarDetalleVenta_cuandoNoExiste_debeRetornar404() throws Exception {
        when(detalleVentaService.findById(99L)).thenReturn(null);

        mockMvc.perform(put("/api/detalle-ventas/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(DETALLE_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void eliminarDetalleVenta_cuandoExiste_debeRetornar204() throws Exception {
        when(detalleVentaService.findById(1L)).thenReturn(detalle(1L));

        mockMvc.perform(delete("/api/detalle-ventas/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void eliminarDetalleVenta_cuandoNoExiste_debeRetornar404() throws Exception {
        when(detalleVentaService.findById(99L)).thenReturn(null);

        mockMvc.perform(delete("/api/detalle-ventas/99"))
                .andExpect(status().isNotFound());
    }
}