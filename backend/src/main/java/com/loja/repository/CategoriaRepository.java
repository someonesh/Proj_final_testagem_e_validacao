package com.loja.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.loja.entity.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
