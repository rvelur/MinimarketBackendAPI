package com.minimarket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.controller.ProductoController;
import com.minimarket.entity.Producto;
import com.minimarket.security.util.JwtUtil;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.ProductoService;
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

@WebMvcTest(controllers = ProductoController.class)
@org.springframework.context.annotation.Import(SecurityConfig.class)
public class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductoService productoService;

    // Se mockean los componentes de seguridad para evitar que falle la inicialización del contexto web
    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

    private Producto productoEjemplo;

    @BeforeEach
    void setUp() {
        productoEjemplo = new Producto();
        productoEjemplo.setId(1L);
    }

    @Test
    @DisplayName("1. Permitir guardar producto si el usuario es ADMINISTRADOR")
    @WithMockUser(username = "admin", roles = {"ADMINISTRADOR"})
    void guardarProducto_ConRolAdmin_DeberiaPermitirAcceso() throws Exception {
        Mockito.when(productoService.save(Mockito.any(Producto.class))).thenReturn(productoEjemplo);

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productoEjemplo)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("2. Denegar guardar producto (403 Forbidden) si el usuario es CAJERO")
    @WithMockUser(username = "cajero", roles = {"CAJERO"})
    void guardarProducto_ConRolInvalido_DeberiaRetornarForbidden() throws Exception {
        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productoEjemplo)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("3. Denegar guardar producto (401/403) si el usuario no está autenticado")
    void guardarProducto_SinAutenticacion_DeberiaRetornarAccesoDenegado() throws Exception {
        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productoEjemplo)))
                // Spring Security sin estado (stateless) responde con 403 u Forbidden al no pasar filtros de auth
                .andExpect(status().isForbidden()); 
    }
}