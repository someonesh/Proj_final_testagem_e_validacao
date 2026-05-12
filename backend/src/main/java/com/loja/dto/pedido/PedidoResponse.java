package com.loja.dto.pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class PedidoResponse {
    private Long id;
    private String estado;
    private BigDecimal total;
    private List<ItemPedidoResponse> itens;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
}