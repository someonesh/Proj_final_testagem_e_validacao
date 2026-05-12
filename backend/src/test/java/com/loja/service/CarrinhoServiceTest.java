package com.loja.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.loja.dto.carrinho.AdicionarItemRequest;
import com.loja.dto.carrinho.AlterarQuantidadeRequest;
import com.loja.entity.Carrinho;
import com.loja.entity.ItemCarrinho;
import com.loja.entity.Produto;
import com.loja.entity.Utilizador;
import com.loja.entity.enums.Perfil;
import com.loja.repository.CarrinhoRepository;
import com.loja.repository.ItemCarrinhoRepository;
import com.loja.repository.ProdutoRepository;
import com.loja.repository.UtilizadorRepository;

@ExtendWith(MockitoExtension.class)
class CarrinhoServiceTest {

    @Mock private CarrinhoRepository carrinhoRepository;
    @Mock private ItemCarrinhoRepository itemCarrinhoRepository;
    @Mock private ProdutoRepository produtoRepository;
    @Mock private UtilizadorRepository utilizadorRepository;

    @InjectMocks
    private CarrinhoService carrinhoService;

    private Utilizador utilizador;
    private Produto produto;
    private Carrinho carrinho;

    @BeforeEach
    void setUp() {
        utilizador = Utilizador.builder()
                .id(1L).nome("João").email("joao@email.com")
                .perfil(Perfil.CLIENTE).ativo(true).build();

        produto = Produto.builder()
                .id(1L).nome("MacBook").preco(new BigDecimal("159999.00"))
                .stock(10).ativo(true).build();

        carrinho = Carrinho.builder()
                .id(1L).utilizador(utilizador)
                .itens(new ArrayList<>()).build();
    }

    @Test
    void adicionarItem_ComDadosValidos_DeveAdicionarAoCarrinho() {
        var request = new AdicionarItemRequest();
        request.setProdutoId(1L);
        request.setQuantidade(2);

        when(utilizadorRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(utilizador));
        when(produtoRepository.findById(1L))
                .thenReturn(Optional.of(produto));
        when(carrinhoRepository.findByUtilizador(utilizador))
                .thenReturn(Optional.of(carrinho));

        carrinhoService.adicionarItem("joao@email.com", request);

        verify(itemCarrinhoRepository, times(1)).save(any(ItemCarrinho.class));
    }

    @Test
    void adicionarItem_ProdutoInativo_DeveLancarExcecao() {
        produto.setAtivo(false);

        var request = new AdicionarItemRequest();
        request.setProdutoId(1L);
        request.setQuantidade(2);

        when(utilizadorRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(utilizador));
        when(produtoRepository.findById(1L))
                .thenReturn(Optional.of(produto));

        assertThrows(RuntimeException.class,
                () -> carrinhoService.adicionarItem("joao@email.com", request));
        verify(itemCarrinhoRepository, never()).save(any());
    }

    @Test
    void adicionarItem_QuantidadeExcedeStock_DeveLancarExcecao() {
        var request = new AdicionarItemRequest();
        request.setProdutoId(1L);
        request.setQuantidade(999);

        when(utilizadorRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(utilizador));
        when(produtoRepository.findById(1L))
                .thenReturn(Optional.of(produto));

        assertThrows(RuntimeException.class,
                () -> carrinhoService.adicionarItem("joao@email.com", request));
        verify(itemCarrinhoRepository, never()).save(any());
    }

    @Test
    void adicionarItem_MesmoItem_DeveIncrementarQuantidade() {
        var itemExistente = ItemCarrinho.builder()
                .id(1L).carrinho(carrinho).produto(produto).quantidade(2).build();
        carrinho.getItens().add(itemExistente);

        var request = new AdicionarItemRequest();
        request.setProdutoId(1L);
        request.setQuantidade(3);

        when(utilizadorRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(utilizador));
        when(produtoRepository.findById(1L))
                .thenReturn(Optional.of(produto));
        when(carrinhoRepository.findByUtilizador(utilizador))
                .thenReturn(Optional.of(carrinho));

        carrinhoService.adicionarItem("joao@email.com", request);

        assertEquals(5, itemExistente.getQuantidade());
        verify(itemCarrinhoRepository, times(1)).save(itemExistente);
    }

    @Test
    void calcularTotal_DeveRetornarSomaCorreta() {
        var item1 = ItemCarrinho.builder()
                .id(1L).carrinho(carrinho).produto(produto).quantidade(2).build();
        var produto2 = Produto.builder()
                .id(2L).nome("SSD").preco(new BigDecimal("7999.00"))
                .stock(50).ativo(true).build();
        var item2 = ItemCarrinho.builder()
                .id(2L).carrinho(carrinho).produto(produto2).quantidade(1).build();
        carrinho.getItens().addAll(java.util.List.of(item1, item2));

        var response = carrinhoService.toResponse(carrinho);

        // total = (159999 * 2) + (7999 * 1) = 327997
        assertEquals(new BigDecimal("327997.00"), response.getTotal());
        assertEquals(2, response.getItens().size());
    }

    @Test
    void alterarQuantidade_QuantidadeExcedeStock_DeveLancarExcecao() {
        var item = ItemCarrinho.builder()
                .id(1L).carrinho(carrinho).produto(produto).quantidade(2).build();

        var request = new AlterarQuantidadeRequest();
        request.setQuantidade(999);

        when(utilizadorRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(utilizador));
        when(itemCarrinhoRepository.findById(1L))
                .thenReturn(Optional.of(item));

        assertThrows(RuntimeException.class,
                () -> carrinhoService.alterarQuantidade("joao@email.com", 1L, request));
    }

    @Test
    void removerItem_ItemNaoExiste_DeveLancarExcecao() {
        when(utilizadorRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(utilizador));
        when(itemCarrinhoRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> carrinhoService.removerItem("joao@email.com", 99L));
    }
}