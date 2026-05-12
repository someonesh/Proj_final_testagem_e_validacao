package com.loja.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.loja.entity.ItemPedido;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Long> {
}