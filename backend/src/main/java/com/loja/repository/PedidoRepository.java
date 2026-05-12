package com.loja.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.loja.entity.Pedido;
import com.loja.entity.Utilizador;
import com.loja.entity.enums.EstadoPedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUtilizadorOrderByDataCriacaoDesc(Utilizador utilizador);
    List<Pedido> findByEstado(EstadoPedido estado);
}