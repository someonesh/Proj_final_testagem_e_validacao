package com.loja.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.loja.dto.auth.LoginRequest;
import com.loja.dto.auth.LoginResponse;
import com.loja.dto.auth.RegistoRequest;
import com.loja.entity.Utilizador;
import com.loja.entity.enums.Perfil;
import com.loja.repository.UtilizadorRepository;
import com.loja.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilizadorRepository utilizadorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public void registar(RegistoRequest request) {
        if (utilizadorRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email já registado");
        }

        var utilizador = Utilizador.builder()
                .nome(request.getNome())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .perfil(Perfil.CLIENTE)
                .ativo(true)
                .build();

        utilizadorRepository.save(utilizador);
    }

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        var utilizador = utilizadorRepository.findByEmail(request.getEmail()).orElseThrow();
        String token = jwtService.gerarToken(utilizador.getEmail(), utilizador.getPerfil().name());

        return new LoginResponse(token, utilizador.getNome(), utilizador.getPerfil().name());
    }

}