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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.loja.dto.auth.LoginRequest;
import com.loja.dto.produto.AtivarDesativarRequest;
import com.loja.dto.produto.ProdutoRequest;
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
class ProdutoControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private ProdutoRepository produtoRepository;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private UtilizadorRepository utilizadorRepository;
    @Autowired private CarrinhoRepository carrinhoRepository;
    @Autowired private ItemCarrinhoRepository itemCarrinhoRepository;
    @Autowired private PedidoRepository pedidoRepository;
    @Autowired private ItemPedidoRepository itemPedidoRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private String tokenAdmin;
    private String tokenCliente;
    private Categoria categoria;

    @BeforeEach
    void setUp() throws Exception {
        itemPedidoRepository.deleteAll();
        pedidoRepository.deleteAll();
        itemCarrinhoRepository.deleteAll();
        carrinhoRepository.deleteAll();
        produtoRepository.deleteAll();
        categoriaRepository.deleteAll();
        utilizadorRepository.deleteAll();

        categoria = categoriaRepository.save(
                Categoria.builder().nome("Portáteis").descricao("Laptops").build());

        utilizadorRepository.save(Utilizador.builder()
                .nome("Admin").email("admin@loja.com")
                .passwordHash(passwordEncoder.encode("admin123"))
                .perfil(Perfil.ADMIN).ativo(true).build());

        utilizadorRepository.save(Utilizador.builder()
                .nome("Cliente").email("cliente@loja.com")
                .passwordHash(passwordEncoder.encode("cliente123"))
                .perfil(Perfil.CLIENTE).ativo(true).build());

        tokenAdmin = obterToken("admin@loja.com", "admin123");
        tokenCliente = obterToken("cliente@loja.com", "cliente123");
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
    void listar_SemToken_DeveRetornar200() throws Exception {
        mockMvc.perform(get("/api/produtos"))
                .andExpect(status().isOk());
    }

    @Test
    void listar_DeveRetornarSoProdutosAtivos() throws Exception {
        produtoRepository.save(Produto.builder()
                .nome("MacBook").preco(new BigDecimal("159999.00"))
                .stock(10).ativo(true).categoria(categoria).build());

        produtoRepository.save(Produto.builder()
                .nome("Produto Inativo").preco(new BigDecimal("100.00"))
                .stock(5).ativo(false).categoria(categoria).build());

        mockMvc.perform(get("/api/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("MacBook"));
    }

    @Test
    void detalhe_ProdutoInativo_DeveRetornarErro() throws Exception {
        var produto = produtoRepository.save(Produto.builder()
                .nome("Produto Inativo").preco(new BigDecimal("100.00"))
                .stock(5).ativo(false).build());

        mockMvc.perform(get("/api/produtos/" + produto.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void criar_SemToken_DeveRetornar401() throws Exception {
        var request = new ProdutoRequest();
        request.setNome("Produto Teste");
        request.setPreco(new BigDecimal("100.00"));
        request.setStock(10);

        mockMvc.perform(post("/api/admin/produtos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void criar_ComTokenCliente_DeveRetornar403() throws Exception {
        var request = new ProdutoRequest();
        request.setNome("Produto Teste");
        request.setPreco(new BigDecimal("100.00"));
        request.setStock(10);

        mockMvc.perform(post("/api/admin/produtos")
                .header("Authorization", "Bearer " + tokenCliente)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void criar_ComTokenAdmin_DeveRetornar201() throws Exception {
        var request = new ProdutoRequest();
        request.setNome("SSD Samsung");
        request.setPreco(new BigDecimal("7999.00"));
        request.setStock(50);
        request.setCategoriaId(categoria.getId());

        mockMvc.perform(post("/api/admin/produtos")
                .header("Authorization", "Bearer " + tokenAdmin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("SSD Samsung"))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void ativarDesativar_ComTokenAdmin_DeveAlterarEstado() throws Exception {
        var produto = produtoRepository.save(Produto.builder()
                .nome("MacBook").preco(new BigDecimal("159999.00"))
                .stock(10).ativo(true).categoria(categoria).build());

        var request = new AtivarDesativarRequest();
        request.setAtivo(false);

        mockMvc.perform(patch("/api/admin/produtos/" + produto.getId() + "/estado")
                .header("Authorization", "Bearer " + tokenAdmin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));
    }

    @Test
    void filtrar_PorNome_DeveRetornarCorretos() throws Exception {
        produtoRepository.save(Produto.builder()
                .nome("MacBook Pro").preco(new BigDecimal("159999.00"))
                .stock(10).ativo(true).build());

        produtoRepository.save(Produto.builder()
                .nome("SSD Samsung").preco(new BigDecimal("7999.00"))
                .stock(50).ativo(true).build());

        mockMvc.perform(get("/api/produtos?nome=mac"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("MacBook Pro"));
    }
    @Test
void finalizar_CarrinhoVazio_DeveRetornarErro() throws Exception {
    mockMvc.perform(post("/api/pedidos")
            .header("Authorization", "Bearer " + tokenCliente))
            .andExpect(status().is4xxClientError());
}
}