package com.loja.service;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.loja.dto.utilizador.EditarPerfilRequest;
import com.loja.entity.Utilizador;
import com.loja.entity.enums.Perfil;
import com.loja.repository.UtilizadorRepository;

@ExtendWith(MockitoExtension.class)
class UtilizadorServiceTest {

    @Mock
    private UtilizadorRepository utilizadorRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UtilizadorService utilizadorService;

    private Utilizador utilizador;

    @BeforeEach
    void setUp() {
        utilizador = Utilizador.builder()
                .id(1L)
                .nome("João Silva")
                .email("joao@email.com")
                .passwordHash("$2a$10$hash")
                .perfil(Perfil.CLIENTE)
                .ativo(true)
                .build();
    }

    @Test
    void obterPerfil_ComEmailValido_DeveRetornarPerfil() {
        when(utilizadorRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(utilizador));

        var response = utilizadorService.obterPerfil("joao@email.com");

        assertEquals("João Silva", response.getNome());
        assertEquals("joao@email.com", response.getEmail());
        assertEquals("CLIENTE", response.getPerfil());
    }

    @Test
    void editarPerfil_ComEmailDuplicado_DeveLancarExcecao() {
        var request = new EditarPerfilRequest();
        request.setNome("João Silva");
        request.setEmail("outro@email.com");

        when(utilizadorRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(utilizador));
        when(utilizadorRepository.existsByEmail("outro@email.com"))
                .thenReturn(true);

        assertThrows(RuntimeException.class,
                () -> utilizadorService.editarPerfil("joao@email.com", request));
    }

    @Test
    void editarPerfil_ComPasswordNova_DeveAtualizarHash() {
        var request = new EditarPerfilRequest();
        request.setNome("João Atualizado");
        request.setEmail("joao@email.com"); // mesmo email — não chama existsByEmail
        request.setPasswordAtual("123456");
        request.setPasswordNova("novaSenha123");

        when(utilizadorRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(utilizador));
        when(passwordEncoder.matches("123456", "$2a$10$hash"))
                .thenReturn(true);
        when(passwordEncoder.encode("novaSenha123"))
                .thenReturn("$2a$10$novoHash");

        utilizadorService.editarPerfil("joao@email.com", request);

        verify(passwordEncoder, times(1)).encode("novaSenha123");
        verify(utilizadorRepository, times(1)).save(any(Utilizador.class));
    }

    @Test
    void editarPerfil_ComPasswordAtualErrada_DeveLancarExcecao() {
        var request = new EditarPerfilRequest();
        request.setNome("João Silva");
        request.setEmail("joao@email.com"); // mesmo email — não chama existsByEmail
        request.setPasswordAtual("passwordErrada");
        request.setPasswordNova("novaSenha123");

        when(utilizadorRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(utilizador));
        when(passwordEncoder.matches("passwordErrada", "$2a$10$hash"))
                .thenReturn(false);

        assertThrows(RuntimeException.class,
                () -> utilizadorService.editarPerfil("joao@email.com", request));
    }
}