package com.loja.service;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.loja.dto.auth.LoginRequest;
import com.loja.dto.auth.RegistoRequest;
import com.loja.entity.Utilizador;
import com.loja.entity.enums.Perfil;
import com.loja.repository.UtilizadorRepository;
import com.loja.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UtilizadorRepository utilizadorRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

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
    void registar_ComDadosValidos_DeveCriarUtilizador() {
        // Arrange
        var request = new RegistoRequest();
        request.setNome("João Silva");
        request.setEmail("joao@email.com");
        request.setPassword("123456");

        when(utilizadorRepository.existsByEmail("joao@email.com")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("$2a$10$hash");

        // Act
        authService.registar(request);

        // Assert
        verify(utilizadorRepository, times(1)).save(any(Utilizador.class));
    }

    @Test
    void registar_ComEmailDuplicado_DeveLancarExcecao() {
        // Arrange
        var request = new RegistoRequest();
        request.setNome("João Silva");
        request.setEmail("joao@email.com");
        request.setPassword("123456");

        when(utilizadorRepository.existsByEmail("joao@email.com")).thenReturn(true);

        // Act & Assert
        assertThrows(RuntimeException.class, () -> authService.registar(request));
        verify(utilizadorRepository, never()).save(any());
    }

    @Test
    void login_ComCredenciaisValidas_DeveRetornarToken() {
        // Arrange
        var request = new LoginRequest();
        request.setEmail("joao@email.com");
        request.setPassword("123456");

        when(utilizadorRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(utilizador));
        when(jwtService.gerarToken("joao@email.com", "CLIENTE"))
                .thenReturn("token.jwt.valido");

        // Act
        var response = authService.login(request);

        // Assert
        assertNotNull(response.getToken());
        assertEquals("João Silva", response.getNome());
        assertEquals("CLIENTE", response.getPerfil());
    }

    @Test
    void login_ComCredenciaisInvalidas_DeveLancarExcecao() {
        // Arrange
        var request = new LoginRequest();
        request.setEmail("joao@email.com");
        request.setPassword("passwordErrada");

        doThrow(new BadCredentialsException("Credenciais inválidas"))
                .when(authenticationManager)
                .authenticate(any(UsernamePasswordAuthenticationToken.class));

        // Act & Assert
        assertThrows(BadCredentialsException.class, () -> authService.login(request));
    }
}