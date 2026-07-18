package com.minimarket.controller;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.service.UsuarioService;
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

import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
@AutoConfigureMockMvc(addFilters = false)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsService userDetailsService;

    private static final String USUARIO_JSON = "{"
            + "\"username\":\"jperez\","
            + "\"password\":\"claveSegura123\","
            + "\"roles\":[{\"id\":3}]"
            + "}";

    private Usuario usuario(Long id) {
        Rol rol = new Rol();
        rol.setId(3L);
        rol.setNombre("CLIENTE");

        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setUsername("jperez");
        usuario.setPassword("hash");
        usuario.setRoles(Set.of(rol));
        return usuario;
    }

    @Test
    @WithMockUser
    void listarUsuarios_debeRetornar200() throws Exception {
        when(usuarioService.findAll()).thenReturn(java.util.List.of(usuario(1L)));

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("jperez")));
    }

    @Test
    @WithMockUser
    void obtenerUsuarioPorId_cuandoExiste_debeRetornar200() throws Exception {
        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario(1L)));

        mockMvc.perform(get("/api/usuarios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("jperez"));
    }

    @Test
    @WithMockUser
    void obtenerUsuarioPorId_cuandoNoExiste_debeRetornar404() throws Exception {
        when(usuarioService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/usuarios/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void guardarUsuario_conDatosValidos_debeRetornar201() throws Exception {
        when(usuarioService.save(any(Usuario.class))).thenReturn(usuario(1L));

        mockMvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(USUARIO_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser
    void guardarUsuario_sinRoles_debeRetornar400() throws Exception {
        String sinRoles = "{\"username\":\"jperez\",\"password\":\"claveSegura123\"}";

        mockMvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(sinRoles))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void guardarUsuario_conPasswordCorta_debeRetornar400() throws Exception {
        String passwordCorta = "{\"username\":\"jperez\",\"password\":\"123\",\"roles\":[{\"id\":3}]}";

        mockMvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(passwordCorta))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void actualizarUsuario_cuandoNoExiste_debeRetornar404() throws Exception {
        when(usuarioService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/usuarios/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(USUARIO_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void actualizarUsuario_cuandoExiste_debeRetornar200() throws Exception {
        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario(1L)));
        when(usuarioService.save(any(Usuario.class))).thenReturn(usuario(1L));

        mockMvc.perform(put("/api/usuarios/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(USUARIO_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void eliminarUsuario_cuandoNoExiste_debeRetornar404() throws Exception {
        when(usuarioService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/usuarios/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void eliminarUsuario_cuandoExiste_debeRetornar204() throws Exception {
        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario(1L)));

        mockMvc.perform(delete("/api/usuarios/1"))
                .andExpect(status().isNoContent());
    }
}