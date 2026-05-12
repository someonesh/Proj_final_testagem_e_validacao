package com.loja.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.loja.dto.carrinho.AdicionarItemRequest;
import com.loja.dto.carrinho.AlterarQuantidadeRequest;
import com.loja.dto.carrinho.CarrinhoResponse;
import com.loja.dto.carrinho.ItemCarrinhoResponse;
import com.loja.entity.Carrinho;
import com.loja.entity.ItemCarrinho;
import com.loja.repository.CarrinhoRepository;
import com.loja.repository.ItemCarrinhoRepository;
import com.loja.repository.ProdutoRepository;
import com.loja.repository.UtilizadorRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CarrinhoService {

    private final CarrinhoRepository carrinhoRepository;
    private final ItemCarrinhoRepository itemCarrinhoRepository;
    private final ProdutoRepository produtoRepository;
    private final UtilizadorRepository utilizadorRepository;

    public CarrinhoResponse obterCarrinho(String email) {
        var utilizador = utilizadorRepository.findByEmail(email).orElseThrow();
        var carrinho = carrinhoRepository.findByUtilizador(utilizador)
                .orElseGet(() -> carrinhoRepository.save(
                        Carrinho.builder().utilizador(utilizador).build()));
        return toResponse(carrinho);
    }

    public CarrinhoResponse adicionarItem(String email, AdicionarItemRequest request) {
        var utilizador = utilizadorRepository.findByEmail(email).orElseThrow();
        var produto = produtoRepository.findById(request.getProdutoId())
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));

        if (!produto.getAtivo()) {
            throw new RuntimeException("Produto inativo não pode ser adicionado ao carrinho");
        }
        if (request.getQuantidade() > produto.getStock()) {
            throw new RuntimeException("Quantidade excede o stock disponível");
        }

        var carrinho = carrinhoRepository.findByUtilizador(utilizador)
                .orElseGet(() -> carrinhoRepository.save(
                        Carrinho.builder().utilizador(utilizador).build()));

        // verifica se produto já está no carrinho
        var itemExistente = carrinho.getItens().stream()
                .filter(i -> i.getProduto().getId().equals(request.getProdutoId()))
                .findFirst();

        if (itemExistente.isPresent()) {
            var item = itemExistente.get();
            int novaQtd = item.getQuantidade() + request.getQuantidade();
            if (novaQtd > produto.getStock()) {
                throw new RuntimeException("Quantidade total excede o stock disponível");
            }
            item.setQuantidade(novaQtd);
            itemCarrinhoRepository.save(item);
        } else {
            var novoItem = ItemCarrinho.builder()
                    .carrinho(carrinho)
                    .produto(produto)
                    .quantidade(request.getQuantidade())
                    .build();
            carrinho.getItens().add(novoItem);
            itemCarrinhoRepository.save(novoItem);
        }

        return toResponse(carrinhoRepository.findByUtilizador(utilizador).orElseThrow());
    }

    public CarrinhoResponse alterarQuantidade(String email, Long itemId,
                                              AlterarQuantidadeRequest request) {
        var utilizador = utilizadorRepository.findByEmail(email).orElseThrow();
        var item = itemCarrinhoRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item não encontrado"));

        if (!item.getCarrinho().getUtilizador().getId().equals(utilizador.getId())) {
            throw new RuntimeException("Item não pertence ao carrinho do utilizador");
        }
        if (request.getQuantidade() > item.getProduto().getStock()) {
            throw new RuntimeException("Quantidade excede o stock disponível");
        }

        item.setQuantidade(request.getQuantidade());
        itemCarrinhoRepository.save(item);

        var carrinho = carrinhoRepository.findByUtilizador(utilizador).orElseThrow();
        return toResponse(carrinho);
    }

    public CarrinhoResponse removerItem(String email, Long itemId) {
        var utilizador = utilizadorRepository.findByEmail(email).orElseThrow();
        var item = itemCarrinhoRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item não encontrado"));

        if (!item.getCarrinho().getUtilizador().getId().equals(utilizador.getId())) {
            throw new RuntimeException("Item não pertence ao carrinho do utilizador");
        }

        itemCarrinhoRepository.delete(item);
        var carrinho = carrinhoRepository.findByUtilizador(utilizador).orElseThrow();
        return toResponse(carrinho);
    }

    public CarrinhoResponse toResponse(Carrinho carrinho) {
        List<ItemCarrinhoResponse> itens = carrinho.getItens().stream()
                .map(i -> new ItemCarrinhoResponse(
                        i.getId(),
                        i.getProduto().getId(),
                        i.getProduto().getNome(),
                        i.getProduto().getPreco(),
                        i.getQuantidade(),
                        i.getProduto().getPreco()
                                .multiply(BigDecimal.valueOf(i.getQuantidade()))
                ))
                .toList();

        BigDecimal total = itens.stream()
                .map(ItemCarrinhoResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CarrinhoResponse(carrinho.getId(), itens, total);
    }
}