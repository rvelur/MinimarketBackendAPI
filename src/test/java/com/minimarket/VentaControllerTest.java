package com.minimarket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.controller.VentaController;
import com.minimarket.entity.Venta;
import com.minimarket.security.util.JwtUtil;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.VentaService;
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

@WebMvcTest(controllers = VentaController.class)
@org.springframework.context.annotation.Import(SecurityConfig.class)
public class VentaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VentaService ventaService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

    private Venta ventaEjemplo;

    @BeforeEach
    void setUp() {
        ventaEjemplo = new Venta();
        ventaEjemplo.setId(1L);
    }

    @Test
    @DisplayName("6. Permitir registrar venta de forma exitosa si el usuario es CAJERO")
    @WithMockUser(username = "cajero", roles = {"CAJERO"})
    void guardarVenta_ConRolCajero_DeberiaPermitirAcceso() throws Exception {
        Mockito.when(ventaService.save(Mockito.any(Venta.class))).thenReturn(ventaEjemplo);

        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ventaEjemplo)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("7. Denegar registrar venta si el usuario posee rol ADMINISTRADOR")
    @WithMockUser(username = "admin", roles = {"ADMINISTRADOR"})
    void guardarVenta_ConRolAdmin_DeberiaRetornarForbidden() throws Exception {
        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ventaEjemplo)))
                .andExpect(status().isForbidden());
    }
}