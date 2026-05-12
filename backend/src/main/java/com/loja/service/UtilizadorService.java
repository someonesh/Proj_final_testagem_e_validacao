package com.loja.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.loja.dto.utilizador.EditarPerfilRequest;
import com.loja.dto.utilizador.PerfilResponse;
import com.loja.repository.UtilizadorRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UtilizadorService {

    private final UtilizadorRepository utilizadorRepository;
    private final PasswordEncoder passwordEncoder;

    public PerfilResponse obterPerfil(String email) {
        var u = utilizadorRepository.findByEmail(email).orElseThrow();
        return new PerfilResponse(u.getId(), u.getNome(), u.getEmail(), u.getPerfil().name());
    }

    public PerfilResponse editarPerfil(String email, EditarPerfilRequest request) {
        var u = utilizadorRepository.findByEmail(email).orElseThrow();

        if (!u.getEmail().equals(request.getEmail()) &&
            utilizadorRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email já está em uso");
        }

        u.setNome(request.getNome());
        u.setEmail(request.getEmail());

        if (request.getPasswordNova() != null && !request.getPasswordNova().isBlank()) {
            if (!passwordEncoder.matches(request.getPasswordAtual(), u.getPasswordHash())) {
                throw new RuntimeException("Password atual incorreta");
            }
            u.setPasswordHash(passwordEncoder.encode(request.getPasswordNova()));
        }

        utilizadorRepository.save(u);
        return new PerfilResponse(u.getId(), u.getNome(), u.getEmail(), u.getPerfil().name());
    }
}