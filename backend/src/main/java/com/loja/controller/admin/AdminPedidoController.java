package com.loja.controller.admin;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.loja.dto.pedido.AtualizarEstadoRequest;
import com.loja.dto.pedido.PedidoResponse;
import com.loja.entity.enums.EstadoPedido;
import com.loja.service.PedidoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/pedidos")
@RequiredArgsConstructor
public class AdminPedidoController {

    private final PedidoService pedidoService;

    @GetMapping
    public ResponseEntity<List<PedidoResponse>> listarTodos(
            @RequestParam(required = false) String estado) {
        EstadoPedido estadoEnum = estado != null
                ? EstadoPedido.valueOf(estado.toUpperCase()) : null;
        return ResponseEntity.ok(pedidoService.listarTodos(estadoEnum));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<PedidoResponse> atualizarEstado(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarEstadoRequest request) {
        return ResponseEntity.ok(
                pedidoService.atualizarEstado(id, request.getEstado().toUpperCase()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<PedidoResponse> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(
                pedidoService.atualizarEstado(id, "CANCELADO"));
    }
}