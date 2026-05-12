package com.loja.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.loja.dto.pedido.PedidoResponse;
import com.loja.service.PedidoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    @PostMapping
    public ResponseEntity<PedidoResponse> finalizar(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.status(201)
                .body(pedidoService.finalizarPedido(user.getUsername()));
    }

    @GetMapping
    public ResponseEntity<List<PedidoResponse>> listar(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(pedidoService.listarDoCliente(user.getUsername()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponse> detalhe(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.obterDetalhe(user.getUsername(), id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<PedidoResponse> cancelar(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        return ResponseEntity.ok(
                pedidoService.cancelarPeloCliente(user.getUsername(), id));
    }
}