package com.loja.dto.pedido;

import jakarta.validation.constraints.NotNull;

public class AtualizarEstadoRequest {

    @NotNull(message = "Estado é obrigatório")
    private String estado;

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
