package com.loja.dto.produto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProdutoResponse {
    private Long id;
    private String nome;
    private String descricao;
    private BigDecimal preco;
    private Integer stock;
    private Boolean ativo;
    private String imagemUrl;
    private String categoriaNome;
    private LocalDateTime dataCriacao;
}
