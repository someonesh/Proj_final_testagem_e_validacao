package com.loja.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.loja.dto.utilizador.EditarPerfilRequest;
import com.loja.dto.utilizador.PerfilResponse;
import com.loja.service.UtilizadorService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/utilizadores")
@RequiredArgsConstructor
public class UtilizadorController {

    private final UtilizadorService utilizadorService;

    @GetMapping("/perfil")
    public ResponseEntity<PerfilResponse> obterPerfil(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(utilizadorService.obterPerfil(user.getUsername()));
    }

    @PutMapping("/perfil")
    public ResponseEntity<PerfilResponse> editarPerfil(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody EditarPerfilRequest request) {
        return ResponseEntity.ok(utilizadorService.editarPerfil(user.getUsername(), request));
    }
}