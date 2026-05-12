package com.loja.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.loja.entity.ItemCarrinho;

public interface ItemCarrinhoRepository extends JpaRepository<ItemCarrinho, Long> {
}