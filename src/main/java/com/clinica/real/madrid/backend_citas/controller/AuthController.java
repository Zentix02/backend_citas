package com.clinica.real.madrid.backend_citas.controller;

import com.clinica.real.madrid.backend_citas.dto.UsuarioRegistroRequest;
import com.clinica.real.madrid.backend_citas.dto.UsuarioLoginRequest;
import com.clinica.real.madrid.backend_citas.dto.UsuarioResponse;
import com.clinica.real.madrid.backend_citas.exception.BadRequestException;
import com.clinica.real.madrid.backend_citas.model.Usuario;
import com.clinica.real.madrid.backend_citas.security.JwtUtil;
import com.clinica.real.madrid.backend_citas.service.UsuarioService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private JwtUtil jwtUtil;

    // ---------------------------
    // Registro de usuario
    // ---------------------------
    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registro(@RequestBody UsuarioRegistroRequest request) {

        // Registrar usuario
        Usuario usuario = usuarioService.registrarUsuario(request);

        // Generar token JWT
        String token = jwtUtil.generateToken(usuario.getCorreo());

        // Retornar DTO de respuesta
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new UsuarioResponse(token, usuario));
    }

    // ---------------------------
    // Login
    // ---------------------------
    @PostMapping("/login")
    public ResponseEntity<UsuarioResponse> login(@RequestBody UsuarioLoginRequest request) {

        // Autenticar usuario
        Usuario usuario = usuarioService.autenticarUsuario(request.getCorreo(), request.getContrasena())
                .orElseThrow(() -> new BadRequestException("Correo o contraseña incorrectos"));

        // Generar token JWT
        String token = jwtUtil.generateToken(usuario.getCorreo());

        // Retornar DTO de respuesta
        return ResponseEntity.ok(new UsuarioResponse(token, usuario));
    }
}
