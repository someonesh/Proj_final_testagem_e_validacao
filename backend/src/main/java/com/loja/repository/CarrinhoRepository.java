package com.loja.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.loja.entity.Carrinho;
import com.loja.entity.Utilizador;

public interface CarrinhoRepository extends JpaRepository<Carrinho, Long> {
    Optional<Carrinho> findByUtilizador(Utilizador utilizador);
}
