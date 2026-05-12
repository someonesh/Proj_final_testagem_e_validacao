package com.loja.dto.pedido;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class ItemPedidoResponse {
    private Long id;
    private Long produtoId;
    private String produtoNome;
    private Integer quantidade;
    private BigDecimal precoUnitario;
    private BigDecimal subtotal;
}
