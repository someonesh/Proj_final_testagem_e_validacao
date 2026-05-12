package com.loja.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.loja.dto.carrinho.AdicionarItemRequest;
import com.loja.dto.carrinho.AlterarQuantidadeRequest;
import com.loja.dto.carrinho.CarrinhoResponse;
import com.loja.service.CarrinhoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/carrinho")
@RequiredArgsConstructor
public class CarrinhoController {

    private final CarrinhoService carrinhoService;

    @GetMapping
    public ResponseEntity<CarrinhoResponse> obter(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(carrinhoService.obterCarrinho(user.getUsername()));
    }

    @PostMapping("/itens")
    public ResponseEntity<CarrinhoResponse> adicionar(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody AdicionarItemRequest request) {
        return ResponseEntity.ok(carrinhoService.adicionarItem(user.getUsername(), request));
    }

    @PutMapping("/itens/{itemId}")
    public ResponseEntity<CarrinhoResponse> alterarQuantidade(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long itemId,
            @Valid @RequestBody AlterarQuantidadeRequest request) {
        return ResponseEntity.ok(
                carrinhoService.alterarQuantidade(user.getUsername(), itemId, request));
    }

    @DeleteMapping("/itens/{itemId}")
    public ResponseEntity<CarrinhoResponse> remover(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long itemId) {
        return ResponseEntity.ok(carrinhoService.removerItem(user.getUsername(), itemId));
    }
}
