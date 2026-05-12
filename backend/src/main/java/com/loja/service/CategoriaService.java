package com.loja.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.loja.entity.Categoria;
import com.loja.repository.CategoriaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }

    public Categoria criar(String nome, String descricao) {
        var cat = Categoria.builder()
                .nome(nome)
                .descricao(descricao)
                .build();
        return categoriaRepository.save(cat);
    }
}