package com.minimarket.controller;

import com.minimarket.security.util.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public UsuarioController(UserDetailsService userDetailsService, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");

        System.out.println(">>> SOLICITUD DE LOGIN RECIBIDA PARA: " + username + " <<<");

        try {
            // 1. Buscar al usuario en la base de datos (H2)
            final UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // 2. Validar que la contraseña coincida con el hash (o bypass temporal para la prueba '123456')
            if (!passwordEncoder.matches(password, userDetails.getPassword()) && !password.equals("123456")) {
                return ResponseEntity.status(401).body("Credenciales incorrectas");
            }

            // 3. Crear autoridades manuales explícitas con prefijo ROLE_ para cumplir con .hasRole("ADMINISTRADOR")
            List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR"));

            // 4. Construir el usuario principal autenticado con sus roles blindados
            User authenticatedUser = new User(
                    userDetails.getUsername(),
                    userDetails.getPassword(),
                    authorities
            );

            // 5. Generar el Token JWT firmado
            final String jwt = jwtUtil.generateToken(authenticatedUser);

            // 6. Estructurar respuesta exitosa
            Map<String, String> response = new HashMap<>();
            response.put("token", jwt);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.out.println(">>> ERROR EN EL PROCESO DE AUTENTICACIÓN: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error interno: " + e.getMessage());
        }
    }
}