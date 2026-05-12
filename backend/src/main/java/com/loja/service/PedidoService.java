package com.loja.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.loja.dto.pedido.ItemPedidoResponse;
import com.loja.dto.pedido.PedidoResponse;
import com.loja.entity.ItemPedido;
import com.loja.entity.Pedido;
import com.loja.entity.enums.EstadoPedido;
import com.loja.repository.CarrinhoRepository;
import com.loja.repository.ItemCarrinhoRepository;
import com.loja.repository.ItemPedidoRepository;
import com.loja.repository.PedidoRepository;
import com.loja.repository.ProdutoRepository;
import com.loja.repository.UtilizadorRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final CarrinhoRepository carrinhoRepository;
    private final ItemCarrinhoRepository itemCarrinhoRepository;
    private final ProdutoRepository produtoRepository;
    private final UtilizadorRepository utilizadorRepository;

    @Transactional
    public PedidoResponse finalizarPedido(String email) {
        var utilizador = utilizadorRepository.findByEmail(email).orElseThrow();
        var carrinho = carrinhoRepository.findByUtilizador(utilizador)
                .orElseThrow(() -> new RuntimeException("Carrinho não encontrado"));

        if (carrinho.getItens().isEmpty()) {
            throw new RuntimeException("Carrinho está vazio");
        }

        for (var item : carrinho.getItens()) {
            if (item.getQuantidade() > item.getProduto().getStock()) {
                throw new RuntimeException("Stock insuficiente para o produto: "
                        + item.getProduto().getNome());
            }
        }

        var pedido = Pedido.builder()
                .utilizador(utilizador)
                .estado(EstadoPedido.PENDENTE)
                .total(BigDecimal.ZERO)
                .build();
        pedidoRepository.save(pedido);

        BigDecimal total = BigDecimal.ZERO;
        for (var item : carrinho.getItens()) {
            var produto = item.getProduto();

            var itemPedido = ItemPedido.builder()
                    .pedido(pedido)
                    .produto(produto)
                    .quantidade(item.getQuantidade())
                    .precoUnitario(produto.getPreco())
                    .build();
            itemPedidoRepository.save(itemPedido);
            pedido.getItens().add(itemPedido);

            produto.setStock(produto.getStock() - item.getQuantidade());
            produtoRepository.save(produto);

            total = total.add(produto.getPreco()
                    .multiply(BigDecimal.valueOf(item.getQuantidade())));
        }

        pedido.setTotal(total);
        pedidoRepository.save(pedido);

        itemCarrinhoRepository.deleteAll(carrinho.getItens());
        carrinho.getItens().clear();
        carrinhoRepository.save(carrinho);

        return toResponse(pedido);
    }

    public List<PedidoResponse> listarDoCliente(String email) {
        var utilizador = utilizadorRepository.findByEmail(email).orElseThrow();
        return pedidoRepository.findByUtilizadorOrderByDataCriacaoDesc(utilizador)
                .stream().map(this::toResponse).toList();
    }

    public PedidoResponse obterDetalhe(String email, Long pedidoId) {
        var utilizador = utilizadorRepository.findByEmail(email).orElseThrow();
        var pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));

        if (!pedido.getUtilizador().getId().equals(utilizador.getId())) {
            throw new RuntimeException("Pedido não pertence ao utilizador");
        }

        return toResponse(pedido);
    }

    @Transactional
    public PedidoResponse cancelarPeloCliente(String email, Long pedidoId) {
        var utilizador = utilizadorRepository.findByEmail(email).orElseThrow();
        var pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));

        if (!pedido.getUtilizador().getId().equals(utilizador.getId())) {
            throw new RuntimeException("Pedido não pertence ao utilizador");
        }
        if (pedido.getEstado() != EstadoPedido.PENDENTE) {
            throw new RuntimeException("Cliente só pode cancelar pedidos PENDENTES");
        }

        reverterStock(pedido);
        pedido.setEstado(EstadoPedido.CANCELADO);
        return toResponse(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse atualizarEstado(Long pedidoId, String novoEstado) {
        var pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));

        var estadoAtual = pedido.getEstado();
        var estadoNovo = EstadoPedido.valueOf(novoEstado);

        validarTransicao(estadoAtual, estadoNovo);

        if (estadoNovo == EstadoPedido.CANCELADO) {
            reverterStock(pedido);
        }

        pedido.setEstado(estadoNovo);
        return toResponse(pedidoRepository.save(pedido));
    }

    public List<PedidoResponse> listarTodos(EstadoPedido estado) {
        List<Pedido> pedidos = estado != null
                ? pedidoRepository.findByEstado(estado)
                : pedidoRepository.findAll();
        return pedidos.stream().map(this::toResponse).toList();
    }

    private void validarTransicao(EstadoPedido atual, EstadoPedido novo) {
        boolean valido = switch (atual) {
            case PENDENTE   -> novo == EstadoPedido.CONFIRMADO || novo == EstadoPedido.CANCELADO;
            case CONFIRMADO -> novo == EstadoPedido.ENVIADO    || novo == EstadoPedido.CANCELADO;
            case ENVIADO    -> novo == EstadoPedido.ENTREGUE;
            default -> false;
        };
        if (!valido) {
            throw new RuntimeException("Transição de estado inválida: "
                    + atual + " → " + novo);
        }
    }

    private void reverterStock(Pedido pedido) {
        for (var item : pedido.getItens()) {
            var produto = item.getProduto();
            produto.setStock(produto.getStock() + item.getQuantidade());
            produtoRepository.save(produto);
        }
    }

    public PedidoResponse toResponse(Pedido p) {
        var itens = p.getItens().stream().map(i -> {
            var item = new ItemPedidoResponse();
            item.setId(i.getId());
            item.setProdutoId(i.getProduto().getId());
            item.setProdutoNome(i.getProduto().getNome());
            item.setQuantidade(i.getQuantidade());
            item.setPrecoUnitario(i.getPrecoUnitario());
            item.setSubtotal(i.getPrecoUnitario()
                    .multiply(BigDecimal.valueOf(i.getQuantidade())));
            return item;
        }).toList();

        var response = new PedidoResponse();
        response.setId(p.getId());
        response.setEstado(p.getEstado().name());
        response.setTotal(p.getTotal());
        response.setItens(itens);
        response.setDataCriacao(p.getDataCriacao());
        response.setDataAtualizacao(p.getDataAtualizacao());
        return response;
    }
}