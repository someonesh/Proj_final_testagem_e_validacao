package com.loja.dto.carrinho;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CarrinhoResponse {
    private Long id;
    private List<ItemCarrinhoResponse> itens;
    private BigDecimal total;
}