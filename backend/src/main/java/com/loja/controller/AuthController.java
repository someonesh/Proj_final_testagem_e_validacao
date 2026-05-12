package com.loja.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.loja.dto.auth.LoginRequest;
import com.loja.dto.auth.LoginResponse;
import com.loja.dto.auth.RegistoRequest;
import com.loja.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registar")
    public ResponseEntity<String> registar(@Valid @RequestBody RegistoRequest request) {
        authService.registar(request);
        return ResponseEntity.status(201).body("Conta criada com sucesso");
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}