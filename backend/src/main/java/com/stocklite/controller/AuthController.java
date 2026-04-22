package com.stocklite.controller;

import com.stocklite.dto.LoginRequest;
import com.stocklite.dto.TokenResponse;
import com.stocklite.model.Usuario;
import com.stocklite.security.TokenService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación")
public class AuthController {

    private final AuthenticationManager authManager;
    private final TokenService tokenService;

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody @Valid LoginRequest request) {
        var auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.contrasena()));
        var usuario = (Usuario) auth.getPrincipal();
        var token   = tokenService.generar(usuario);
        return ResponseEntity.ok(
                new TokenResponse(token, usuario.getNombre(), usuario.getEmail(), usuario.getRol().name()));
    }
}
