package com.loja.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.loja.dto.auth.LoginRequest;
import com.loja.dto.auth.RegistoRequest;
import com.loja.entity.Utilizador;
import com.loja.entity.enums.Perfil;
import com.loja.repository.UtilizadorRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UtilizadorRepository utilizadorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        utilizadorRepository.deleteAll();
    }

    @Test
    void registar_ComDadosValidos_DeveRetornar201() throws Exception {
        var request = new RegistoRequest();
        request.setNome("João Silva");
        request.setEmail("joao@email.com");
        request.setPassword("123456");

        mockMvc.perform(post("/api/auth/registar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().string("Conta criada com sucesso"));
    }

@Test
void registar_ComEmailDuplicado_DeveRetornarErro() throws Exception {
    var u = Utilizador.builder()
            .nome("João Silva")
            .email("joao@email.com")
            .passwordHash(passwordEncoder.encode("123456"))
            .perfil(Perfil.CLIENTE)
            .ativo(true)
            .build();
    utilizadorRepository.save(u);

    var request = new RegistoRequest();
    request.setNome("Outro Nome");
    request.setEmail("joao@email.com");
    request.setPassword("123456");

    mockMvc.perform(post("/api/auth/registar")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isConflict()); // 409
}

    @Test
    void registar_ComPasswordCurta_DeveRetornar400() throws Exception {
        var request = new RegistoRequest();
        request.setNome("João Silva");
        request.setEmail("joao@email.com");
        request.setPassword("123"); // menos de 6 caracteres

        mockMvc.perform(post("/api/auth/registar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_ComCredenciaisValidas_DeveRetornarToken() throws Exception {
        // cria utilizador
        var u = Utilizador.builder()
                .nome("João Silva")
                .email("joao@email.com")
                .passwordHash(passwordEncoder.encode("123456"))
                .perfil(Perfil.CLIENTE)
                .ativo(true)
                .build();
        utilizadorRepository.save(u);

        var request = new LoginRequest();
        request.setEmail("joao@email.com");
        request.setPassword("123456");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.nome").value("João Silva"))
                .andExpect(jsonPath("$.perfil").value("CLIENTE"));
    }

    @Test
    void login_ComPasswordErrada_DeveRetornar401() throws Exception {
        var u = Utilizador.builder()
                .nome("João Silva")
                .email("joao@email.com")
                .passwordHash(passwordEncoder.encode("123456"))
                .perfil(Perfil.CLIENTE)
                .ativo(true)
                .build();
        utilizadorRepository.save(u);

        var request = new LoginRequest();
        request.setEmail("joao@email.com");
        request.setPassword("passwordErrada");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void perfil_SemToken_DeveRetornar401() throws Exception {
        mockMvc.perform(get("/api/utilizadores/perfil"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void perfil_ComTokenValido_DeveRetornarDados() throws Exception {
        // cria e faz login para obter token
        var u = Utilizador.builder()
                .nome("João Silva")
                .email("joao@email.com")
                .passwordHash(passwordEncoder.encode("123456"))
                .perfil(Perfil.CLIENTE)
                .ativo(true)
                .build();
        utilizadorRepository.save(u);

        var loginRequest = new LoginRequest();
        loginRequest.setEmail("joao@email.com");
        loginRequest.setPassword("123456");

        var loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andReturn();

        var response = objectMapper.readTree(
                loginResult.getResponse().getContentAsString());
        var token = response.get("token").asText();

        // usa token para aceder ao perfil
        mockMvc.perform(get("/api/utilizadores/perfil")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("joao@email.com"))
                .andExpect(jsonPath("$.nome").value("João Silva"))
                .andExpect(jsonPath("$.perfil").value("CLIENTE"));
    }
}