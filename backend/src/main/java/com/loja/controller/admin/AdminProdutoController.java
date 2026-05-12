package com.loja.controller.admin;

import com.loja.dto.produto.*;
import com.loja.service.ProdutoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/produtos")
@RequiredArgsConstructor
public class AdminProdutoController {

    private final ProdutoService produtoService;

    @GetMapping
    public ResponseEntity<List<ProdutoResponse>> listarTodos() {
        return ResponseEntity.ok(produtoService.listarTodos());
    }

    @PostMapping
    public ResponseEntity<ProdutoResponse> criar(@Valid @RequestBody ProdutoRequest request) {
        return ResponseEntity.status(201).body(produtoService.criar(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProdutoResponse> editar(
            @PathVariable Long id,
            @Valid @RequestBody ProdutoRequest request) {
        return ResponseEntity.ok(produtoService.editar(id, request));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ProdutoResponse> ativarDesativar(
            @PathVariable Long id,
            @RequestBody AtivarDesativarRequest request) {
        return ResponseEntity.ok(produtoService.ativarDesativar(id, request.getAtivo()));
    }
}