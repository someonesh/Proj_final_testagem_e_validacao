package com.loja.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.loja.entity.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    List<Produto> findAll(); 
    List<Produto> findByAtivoTrue();

    @Query("SELECT p FROM Produto p WHERE p.ativo = true " +
           "AND (:nome IS NULL OR LOWER(p.nome) LIKE LOWER(CONCAT('%', :nome, '%'))) " +
           "AND (:categoriaId IS NULL OR p.categoria.id = :categoriaId) " +
           "AND (:precoMin IS NULL OR p.preco >= :precoMin) " +
           "AND (:precoMax IS NULL OR p.preco <= :precoMax)")
    List<Produto> filtrar(
            @Param("nome") String nome,
            @Param("categoriaId") Long categoriaId,
            @Param("precoMin") BigDecimal precoMin,
            @Param("precoMax") BigDecimal precoMax
    );

    Optional<Produto> findByIdAndAtivoTrue(Long id);
}
