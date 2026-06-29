package com.minimarket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.controller.InventarioController;
import com.minimarket.entity.Inventario;
import com.minimarket.security.util.JwtUtil;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.InventarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import com.minimarket.security.config.SecurityConfig;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = InventarioController.class)
@org.springframework.context.annotation.Import(SecurityConfig.class)
public class InventarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InventarioService inventarioService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

    private Inventario inventarioEjemplo;

    @BeforeEach
    void setUp() {
        inventarioEjemplo = new Inventario();
        inventarioEjemplo.setId(1L);
    }

    @Test
    @DisplayName("4. Permitir registrar inventario si el usuario es CAJERO o ADMINISTRADOR")
    @WithMockUser(username = "cajero", roles = {"CAJERO"})
    void registrarMovimiento_ConRolValido_DeberiaPermitirAcceso() throws Exception {
        Mockito.when(inventarioService.save(Mockito.any(Inventario.class))).thenReturn(inventarioEjemplo);

        mockMvc.perform(post("/api/inventarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inventarioEjemplo)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("5. Denegar registrar inventario si el usuario es un CLIENTE sin privilegios")
    @WithMockUser(username = "cliente", roles = {"CLIENTE"})
    void registrarMovimiento_ConRolInvalido_DeberiaRetornarForbidden() throws Exception {
        mockMvc.perform(post("/api/inventarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inventarioEjemplo)))
                .andExpect(status().isForbidden());
    }
}