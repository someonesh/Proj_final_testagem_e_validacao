package com.loja.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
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

import com.loja.entity.Carrinho;
import com.loja.entity.ItemCarrinho;
import com.loja.entity.ItemPedido;
import com.loja.entity.Pedido;
import com.loja.entity.Produto;
import com.loja.entity.Utilizador;
import com.loja.entity.enums.EstadoPedido;
import com.loja.entity.enums.Perfil;
import com.loja.repository.CarrinhoRepository;
import com.loja.repository.ItemCarrinhoRepository;
import com.loja.repository.ItemPedidoRepository;
import com.loja.repository.PedidoRepository;
import com.loja.repository.ProdutoRepository;
import com.loja.repository.UtilizadorRepository;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock private PedidoRepository pedidoRepository;
    @Mock private ItemPedidoRepository itemPedidoRepository;
    @Mock private CarrinhoRepository carrinhoRepository;
    @Mock private ItemCarrinhoRepository itemCarrinhoRepository;
    @Mock private ProdutoRepository produtoRepository;
    @Mock private UtilizadorRepository utilizadorRepository;

    @InjectMocks
    private PedidoService pedidoService;

    private Utilizador utilizador;
    private Produto produto;
    private Carrinho carrinho;
    private Pedido pedido;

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

        pedido = Pedido.builder()
                .id(1L).utilizador(utilizador)
                .estado(EstadoPedido.PENDENTE)
                .total(new BigDecimal("159999.00"))
                .itens(new ArrayList<>()).build();
    }

    @Test
    void finalizarPedido_CarrinhoVazio_DeveLancarExcecao() {
        when(utilizadorRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(utilizador));
        when(carrinhoRepository.findByUtilizador(utilizador))
                .thenReturn(Optional.of(carrinho));

        assertThrows(RuntimeException.class,
                () -> pedidoService.finalizarPedido("joao@email.com"));
    }

    @Test
    void finalizarPedido_StockInsuficiente_DeveLancarExcecao() {
        produto.setStock(1);
        var item = ItemCarrinho.builder()
                .id(1L).carrinho(carrinho).produto(produto).quantidade(5).build();
        carrinho.getItens().add(item);

        when(utilizadorRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(utilizador));
        when(carrinhoRepository.findByUtilizador(utilizador))
                .thenReturn(Optional.of(carrinho));

        assertThrows(RuntimeException.class,
                () -> pedidoService.finalizarPedido("joao@email.com"));
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void cancelarPeloCliente_EstadoPendente_DeveReverterStock() {
        var itemPedido = ItemPedido.builder()
                .id(1L).pedido(pedido).produto(produto).quantidade(2)
                .precoUnitario(new BigDecimal("159999.00")).build();
        pedido.getItens().add(itemPedido);

        when(utilizadorRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(utilizador));
        when(pedidoRepository.findById(1L))
                .thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class)))
                .thenReturn(pedido);

        pedidoService.cancelarPeloCliente("joao@email.com", 1L);

        assertEquals(EstadoPedido.CANCELADO, pedido.getEstado());
        assertEquals(12, produto.getStock());
        verify(produtoRepository, times(1)).save(produto);
    }

    @Test
    void cancelarPeloCliente_EstadoConfirmado_DeveLancarExcecao() {
        pedido.setEstado(EstadoPedido.CONFIRMADO);

        when(utilizadorRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(utilizador));
        when(pedidoRepository.findById(1L))
                .thenReturn(Optional.of(pedido));

        assertThrows(RuntimeException.class,
                () -> pedidoService.cancelarPeloCliente("joao@email.com", 1L));
    }

    @Test
    void atualizarEstado_TransicaoValida_DeveAtualizar() {
        when(pedidoRepository.findById(1L))
                .thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class)))
                .thenReturn(pedido);

        pedidoService.atualizarEstado(1L, "CONFIRMADO");

        assertEquals(EstadoPedido.CONFIRMADO, pedido.getEstado());
    }

    @Test
    void atualizarEstado_TransicaoInvalida_DeveLancarExcecao() {
        when(pedidoRepository.findById(1L))
                .thenReturn(Optional.of(pedido));

        assertThrows(RuntimeException.class,
                () -> pedidoService.atualizarEstado(1L, "ENTREGUE"));
    }

    @Test
    void atualizarEstado_CancelarConfirmado_DeveReverterStock() {
        pedido.setEstado(EstadoPedido.CONFIRMADO);
        var itemPedido = ItemPedido.builder()
                .id(1L).pedido(pedido).produto(produto).quantidade(3)
                .precoUnitario(new BigDecimal("159999.00")).build();
        pedido.getItens().add(itemPedido);

        when(pedidoRepository.findById(1L))
                .thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class)))
                .thenReturn(pedido);

        pedidoService.atualizarEstado(1L, "CANCELADO");

        assertEquals(EstadoPedido.CANCELADO, pedido.getEstado());
        assertEquals(13, produto.getStock());
        verify(produtoRepository, times(1)).save(produto);
    }

    @Test
    void listarDoCliente_DeveRetornarSoPedidosDoUtilizador() {
        when(utilizadorRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(utilizador));
        when(pedidoRepository.findByUtilizadorOrderByDataCriacaoDesc(utilizador))
                .thenReturn(List.of(pedido));

        var resultado = pedidoService.listarDoCliente("joao@email.com");

        assertEquals(1, resultado.size());
        assertEquals("PENDENTE", resultado.get(0).getEstado());
    }
}