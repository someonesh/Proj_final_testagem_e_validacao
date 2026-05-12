package com.loja.controller;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.loja.dto.auth.LoginRequest;
import com.loja.dto.carrinho.AdicionarItemRequest;
import com.loja.dto.carrinho.AlterarQuantidadeRequest;
import com.loja.entity.Categoria;
import com.loja.entity.Produto;
import com.loja.entity.Utilizador;
import com.loja.entity.enums.Perfil;
import com.loja.repository.CarrinhoRepository;
import com.loja.repository.CategoriaRepository;
import com.loja.repository.ItemCarrinhoRepository;
import com.loja.repository.ProdutoRepository;
import com.loja.repository.UtilizadorRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CarrinhoControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UtilizadorRepository utilizadorRepository;
    @Autowired private ProdutoRepository produtoRepository;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private CarrinhoRepository carrinhoRepository;
    @Autowired private ItemCarrinhoRepository itemCarrinhoRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private String tokenCliente;
    private Produto produto1;
    private Produto produto2;

    @BeforeEach
    void setUp() throws Exception {
        itemCarrinhoRepository.deleteAll();
        carrinhoRepository.deleteAll();
        produtoRepository.deleteAll();
        categoriaRepository.deleteAll();
        utilizadorRepository.deleteAll();

        // cria categoria
        var categoria = categoriaRepository.save(
                Categoria.builder().nome("Portáteis").descricao("Laptops").build());

        // cria produtos
        produto1 = produtoRepository.save(Produto.builder()
                .nome("MacBook Pro").preco(new BigDecimal("159999.00"))
                .stock(10).ativo(true).categoria(categoria).build());

        produto2 = produtoRepository.save(Produto.builder()
                .nome("SSD Samsung").preco(new BigDecimal("7999.00"))
                .stock(50).ativo(true).categoria(categoria).build());

        // cria cliente
        utilizadorRepository.save(Utilizador.builder()
                .nome("João Silva").email("joao@email.com")
                .passwordHash(passwordEncoder.encode("123456"))
                .perfil(Perfil.CLIENTE).ativo(true).build());

        tokenCliente = obterToken("joao@email.com", "123456");
    }

    private String obterToken(String email, String password) throws Exception {
        var request = new LoginRequest();
        request.setEmail(email);
        request.setPassword(password);

        var result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andReturn();

        var response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get("token").asText();
    }

    @Test
    void obterCarrinho_SemToken_DeveRetornar401() throws Exception {
        mockMvc.perform(get("/api/carrinho"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void obterCarrinho_ComToken_DeveRetornarCarrinhoVazio() throws Exception {
        mockMvc.perform(get("/api/carrinho")
                .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens").isArray())
                .andExpect(jsonPath("$.itens.length()").value(0))
                .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void adicionarItem_ComDadosValidos_DeveRetornarCarrinho() throws Exception {
        var request = new AdicionarItemRequest();
        request.setProdutoId(produto1.getId());
        request.setQuantidade(2);

        mockMvc.perform(post("/api/carrinho/itens")
                .header("Authorization", "Bearer " + tokenCliente)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens.length()").value(1))
                .andExpect(jsonPath("$.itens[0].produtoNome").value("MacBook Pro"))
                .andExpect(jsonPath("$.itens[0].quantidade").value(2));
    }

    @Test
    void adicionarItem_QuantidadeExcedeStock_DeveRetornarErro() throws Exception {
        var request = new AdicionarItemRequest();
        request.setProdutoId(produto1.getId());
        request.setQuantidade(999);

        mockMvc.perform(post("/api/carrinho/itens")
                .header("Authorization", "Bearer " + tokenCliente)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is5xxServerError());
    }

@Test
void adicionarItem_ProdutoInativo_DeveRetornarErro() throws Exception {
    var produtoInativo = produtoRepository.save(Produto.builder()
            .nome("Produto Inativo").preco(new BigDecimal("100.00"))
            .stock(10).ativo(false).build());

    var request = new AdicionarItemRequest();
    request.setProdutoId(produtoInativo.getId());
    request.setQuantidade(1);

    mockMvc.perform(post("/api/carrinho/itens")
            .header("Authorization", "Bearer " + tokenCliente)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isNotFound()); // 404
}

    @Test
    void alterarQuantidade_ComDadosValidos_DeveAtualizarCarrinho() throws Exception {
        // adiciona item primeiro
        var addRequest = new AdicionarItemRequest();
        addRequest.setProdutoId(produto1.getId());
        addRequest.setQuantidade(2);

        var addResult = mockMvc.perform(post("/api/carrinho/itens")
                .header("Authorization", "Bearer " + tokenCliente)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addRequest)))
                .andReturn();

        var carrinhoResponse = objectMapper.readTree(
                addResult.getResponse().getContentAsString());
        var itemId = carrinhoResponse.get("itens").get(0).get("id").asLong();

        // altera quantidade
        var alterarRequest = new AlterarQuantidadeRequest();
        alterarRequest.setQuantidade(5);

        mockMvc.perform(put("/api/carrinho/itens/" + itemId)
                .header("Authorization", "Bearer " + tokenCliente)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(alterarRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].quantidade").value(5));
    }

    @Test
    void removerItem_ComDadosValidos_DeveRemoverDoCarrinho() throws Exception {
        // adiciona item
        var addRequest = new AdicionarItemRequest();
        addRequest.setProdutoId(produto1.getId());
        addRequest.setQuantidade(1);

        var addResult = mockMvc.perform(post("/api/carrinho/itens")
                .header("Authorization", "Bearer " + tokenCliente)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addRequest)))
                .andReturn();

        var carrinhoResponse = objectMapper.readTree(
                addResult.getResponse().getContentAsString());
        var itemId = carrinhoResponse.get("itens").get(0).get("id").asLong();

        // remove item
        mockMvc.perform(delete("/api/carrinho/itens/" + itemId)
                .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens.length()").value(0))
                .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void totalCarrinho_DeveSerCalculadoCorretamente() throws Exception {
        // adiciona produto 1 — quantidade 2
        var req1 = new AdicionarItemRequest();
        req1.setProdutoId(produto1.getId());
        req1.setQuantidade(2);

        mockMvc.perform(post("/api/carrinho/itens")
                .header("Authorization", "Bearer " + tokenCliente)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req1)))
                .andExpect(status().isOk());

        // adiciona produto 2 — quantidade 1
        var req2 = new AdicionarItemRequest();
        req2.setProdutoId(produto2.getId());
        req2.setQuantidade(1);

        mockMvc.perform(post("/api/carrinho/itens")
                .header("Authorization", "Bearer " + tokenCliente)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req2)))
                .andExpect(status().isOk());

        // verifica total = (159999 * 2) + (7999 * 1) = 327997
        mockMvc.perform(get("/api/carrinho")
                .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens.length()").value(2))
                .andExpect(jsonPath("$.total").value(327997.00));
    }
}