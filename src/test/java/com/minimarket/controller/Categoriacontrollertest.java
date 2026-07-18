package com.minimarket.controller;

import com.minimarket.entity.Categoria;
import com.minimarket.service.CategoriaService;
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

/**
 * Pruebas de la lógica de negocio de CategoriaController (200/404).
 * La autorización por rol ya se valida en detalle en
 * ProductoControllerAuthorizationTest, así que aquí NO se importa
 * SecurityConfig: se usa @WithMockUser genérico solo para satisfacer
 * la autenticación por defecto que exige Spring Security en el
 * contexto de @WebMvcTest, y el foco queda 100% en el comportamiento
 * del controlador.
 */
@WebMvcTest(CategoriaController.class)
@AutoConfigureMockMvc(addFilters = false)
class CategoriaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CategoriaService categoriaService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsService userDetailsService;

    private static final String CATEGORIA_JSON = "{\"nombre\":\"Bebidas\"}";

    @Test
    @WithMockUser
    void listarCategorias_debeRetornar200ConLaLista() throws Exception {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Lácteos");
        when(categoriaService.findAll()).thenReturn(List.of(categoria));

        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Lácteos")));
    }

    @Test
    @WithMockUser
    void obtenerCategoriaPorId_cuandoExiste_debeRetornar200() throws Exception {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Lácteos");
        when(categoriaService.findById(1L)).thenReturn(categoria);

        mockMvc.perform(get("/api/categorias/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Lácteos"));
    }

    @Test
    @WithMockUser
    void obtenerCategoriaPorId_cuandoNoExiste_debeRetornar404() throws Exception {
        when(categoriaService.findById(99L)).thenReturn(null);

        mockMvc.perform(get("/api/categorias/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void guardarCategoria_debeRetornar201ConLaCategoriaCreada() throws Exception {
        Categoria guardada = new Categoria();
        guardada.setId(1L);
        guardada.setNombre("Bebidas");
        when(categoriaService.save(any(Categoria.class))).thenReturn(guardada);

        mockMvc.perform(post("/api/categorias")
                .contentType(MediaType.APPLICATION_JSON)
                .content(CATEGORIA_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser
    void actualizarCategoria_cuandoExiste_debeRetornar200() throws Exception {
        Categoria existente = new Categoria();
        existente.setId(1L);
        existente.setNombre("Lácteos");
        Categoria actualizada = new Categoria();
        actualizada.setId(1L);
        actualizada.setNombre("Lácteos y derivados");

        when(categoriaService.findById(1L)).thenReturn(existente);
        when(categoriaService.save(any(Categoria.class))).thenReturn(actualizada);

        mockMvc.perform(put("/api/categorias/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Lácteos y derivados\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Lácteos y derivados"));
    }

    @Test
    @WithMockUser
    void actualizarCategoria_cuandoNoExiste_debeRetornar404() throws Exception {
        when(categoriaService.findById(99L)).thenReturn(null);

        mockMvc.perform(put("/api/categorias/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(CATEGORIA_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void eliminarCategoria_cuandoExiste_debeRetornar204() throws Exception {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        when(categoriaService.findById(1L)).thenReturn(categoria);

        mockMvc.perform(delete("/api/categorias/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void eliminarCategoria_cuandoNoExiste_debeRetornar404() throws Exception {
        when(categoriaService.findById(99L)).thenReturn(null);

        mockMvc.perform(delete("/api/categorias/99"))
                .andExpect(status().isNotFound());
    }
}