package com.loja.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.loja.dto.produto.ProdutoRequest;
import com.loja.dto.produto.ProdutoResponse;
import com.loja.entity.Produto;
import com.loja.repository.CategoriaRepository;
import com.loja.repository.ProdutoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;

    public List<ProdutoResponse> listar(String nome, Long categoriaId,
                                        BigDecimal precoMin, BigDecimal precoMax) {
        return produtoRepository.filtrar(nome, categoriaId, precoMin, precoMax)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ProdutoResponse> listarTodos() {
    return produtoRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
}

    public ProdutoResponse obterDetalhe(Long id) {
        var produto = produtoRepository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado ou inativo"));
        return toResponse(produto);
    }

    public ProdutoResponse criar(ProdutoRequest request) {
        validarPrecoEStock(request.getPreco(), request.getStock());

        var produto = Produto.builder()
                .nome(request.getNome())
                .descricao(request.getDescricao())
                .preco(request.getPreco())
                .stock(request.getStock())
                .imagemUrl(request.getImagemUrl())
                .ativo(true)
                .build();

        if (request.getCategoriaId() != null) {
            var categoria = categoriaRepository.findById(request.getCategoriaId())
                    .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));
            produto.setCategoria(categoria);
        }

        return toResponse(produtoRepository.save(produto));
    }

    public ProdutoResponse editar(Long id, ProdutoRequest request) {
        var produto = produtoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));

        validarPrecoEStock(request.getPreco(), request.getStock());

        produto.setNome(request.getNome());
        produto.setDescricao(request.getDescricao());
        produto.setPreco(request.getPreco());
        produto.setStock(request.getStock());
        produto.setImagemUrl(request.getImagemUrl());

        if (request.getCategoriaId() != null) {
            var categoria = categoriaRepository.findById(request.getCategoriaId())
                    .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));
            produto.setCategoria(categoria);
        }

        return toResponse(produtoRepository.save(produto));
    }

    public ProdutoResponse ativarDesativar(Long id, Boolean ativo) {
        var produto = produtoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
        produto.setAtivo(ativo);
        return toResponse(produtoRepository.save(produto));
    }

    private void validarPrecoEStock(BigDecimal preco, Integer stock) {
        if (preco != null && preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Preço deve ser maior que zero");
        }
        if (stock != null && stock < 0) {
            throw new RuntimeException("Stock não pode ser negativo");
        }
    }

    public ProdutoResponse toResponse(Produto p) {
        return new ProdutoResponse(
                p.getId(),
                p.getNome(),
                p.getDescricao(),
                p.getPreco(),
                p.getStock(),
                p.getAtivo(),
                p.getImagemUrl(),
                p.getCategoria() != null ? p.getCategoria().getNome() : null,
                p.getDataCriacao()
        );
    }
}