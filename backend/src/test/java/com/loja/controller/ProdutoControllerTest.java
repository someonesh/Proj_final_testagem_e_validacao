package com.loja.controller;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.loja.dto.auth.LoginRequest;
import com.loja.dto.carrinho.AdicionarItemRequest;
import com.loja.dto.pedido.AtualizarEstadoRequest;
import com.loja.entity.Categoria;
import com.loja.entity.Produto;
import com.loja.entity.Utilizador;
import com.loja.entity.enums.Perfil;
import com.loja.repository.CarrinhoRepository;
import com.loja.repository.CategoriaRepository;
import com.loja.repository.ItemCarrinhoRepository;
import com.loja.repository.ItemPedidoRepository;
import com.loja.repository.PedidoRepository;
import com.loja.repository.ProdutoRepository;
import com.loja.repository.UtilizadorRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PedidoControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UtilizadorRepository utilizadorRepository;
    @Autowired private ProdutoRepository produtoRepository;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private CarrinhoRepository carrinhoRepository;
    @Autowired private ItemCarrinhoRepository itemCarrinhoRepository;
    @Autowired private PedidoRepository pedidoRepository;
    @Autowired private ItemPedidoRepository itemPedidoRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private String tokenCliente;
    private String tokenAdmin;
    private Produto produto;

    @BeforeEach
    void setUp() throws Exception {
        itemPedidoRepository.deleteAll();
        pedidoRepository.deleteAll();
        itemCarrinhoRepository.deleteAll();
        carrinhoRepository.deleteAll();
        produtoRepository.deleteAll();
        categoriaRepository.deleteAll();
        utilizadorRepository.deleteAll();

        var categoria = categoriaRepository.save(
                Categoria.builder().nome("Portáteis").descricao("Laptops").build());

        produto = produtoRepository.save(Produto.builder()
                .nome("MacBook Pro").preco(new BigDecimal("159999.00"))
                .stock(10).ativo(true).categoria(categoria).build());

        utilizadorRepository.save(Utilizador.builder()
                .nome("João Silva").email("joao@email.com")
                .passwordHash(passwordEncoder.encode("123456"))
                .perfil(Perfil.CLIENTE).ativo(true).build());

        utilizadorRepository.save(Utilizador.builder()
                .nome("Admin").email("admin@loja.com")
                .passwordHash(passwordEncoder.encode("admin123"))
                .perfil(Perfil.ADMIN).ativo(true).build());

        tokenCliente = obterToken("joao@email.com", "123456");
        tokenAdmin = obterToken("admin@loja.com", "admin123");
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

    private long criarPedido() throws Exception {
        var addRequest = new AdicionarItemRequest();
        addRequest.setProdutoId(produto.getId());
        addRequest.setQuantidade(1);

        mockMvc.perform(post("/api/carrinho/itens")
                .header("Authorization", "Bearer " + tokenCliente)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addRequest)))
                .andExpect(status().isOk());

        var result = mockMvc.perform(post("/api/pedidos")
                .header("Authorization", "Bearer " + tokenCliente))
                .andReturn();

        var response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get("id").asLong();
    }

    @Test
    void finalizar_CarrinhoVazio_DeveRetornarErro() throws Exception {
        mockMvc.perform(post("/api/pedidos")
                .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void finalizar_ComItens_DeveRetornar201() throws Exception {
        var addRequest = new AdicionarItemRequest();
        addRequest.setProdutoId(produto.getId());
        addRequest.setQuantidade(2);

        mockMvc.perform(post("/api/carrinho/itens")
                .header("Authorization", "Bearer " + tokenCliente)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addRequest)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/pedidos")
                .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDENTE"))
                .andExpect(jsonPath("$.total").value(319998.00));
    }

    @Test
    void finalizar_DeveDecrementarStock() throws Exception {
        var addRequest = new AdicionarItemRequest();
        addRequest.setProdutoId(produto.getId());
        addRequest.setQuantidade(3);

        mockMvc.perform(post("/api/carrinho/itens")
                .header("Authorization", "Bearer " + tokenCliente)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addRequest)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/pedidos")
                .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isCreated());

        var produtoAtualizado = produtoRepository.findById(produto.getId()).orElseThrow();
        assertEquals(7, produtoAtualizado.getStock());
    }

    @Test
    void listar_DeveRetornarHistorico() throws Exception {
        criarPedido();

        mockMvc.perform(get("/api/pedidos")
                .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].estado").value("PENDENTE"));
    }

    @Test
    void cancelar_EstadoPendente_DeveReverterStock() throws Exception {
        long pedidoId = criarPedido();

        mockMvc.perform(delete("/api/pedidos/" + pedidoId)
                .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADO"));

        var produtoAtualizado = produtoRepository.findById(produto.getId()).orElseThrow();
        assertEquals(10, produtoAtualizado.getStock());
    }

    @Test
    void cancelar_EstadoConfirmado_PeloCliente_DeveRetornarErro() throws Exception {
        long pedidoId = criarPedido();

        var request = new AtualizarEstadoRequest();
        request.setEstado("CONFIRMADO");

        mockMvc.perform(patch("/api/admin/pedidos/" + pedidoId + "/estado")
                .header("Authorization", "Bearer " + tokenAdmin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/pedidos/" + pedidoId)
                .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().is5xxServerError());
    }

    @Test
    void atualizarEstado_TransicaoValida_DeveAtualizar() throws Exception {
        long pedidoId = criarPedido();

        var request = new AtualizarEstadoRequest();
        request.setEstado("CONFIRMADO");

        mockMvc.perform(patch("/api/admin/pedidos/" + pedidoId + "/estado")
                .header("Authorization", "Bearer " + tokenAdmin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CONFIRMADO"));
    }

    @Test
    void atualizarEstado_TransicaoInvalida_DeveRetornarErro() throws Exception {
        long pedidoId = criarPedido();

        var request = new AtualizarEstadoRequest();
        request.setEstado("ENTREGUE");

        mockMvc.perform(patch("/api/admin/pedidos/" + pedidoId + "/estado")
                .header("Authorization", "Bearer " + tokenAdmin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is5xxServerError());
    }

    @Test
    void listarTodos_Admin_DeveRetornarTodos() throws Exception {
        criarPedido();

        mockMvc.perform(get("/api/admin/pedidos")
                .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void listarTodos_SemToken_DeveRetornar401() throws Exception {
        mockMvc.perform(get("/api/admin/pedidos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listarTodos_ComTokenCliente_DeveRetornar403() throws Exception {
        mockMvc.perform(get("/api/admin/pedidos")
                .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isForbidden());
    }
}

