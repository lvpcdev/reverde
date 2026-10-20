package com.andrades.corp.service;

import com.andrades.corp.dto.PedidoVendaDTO.*;
import com.andrades.corp.entities.PedidoVendaItem;
import com.andrades.corp.entities.PedidoVenda;
import com.andrades.corp.entities.PedidoVenda.Status;
import com.andrades.corp.repository.PedidoVendaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
@Service
public class PedidoVendaService {

    private final PedidoVendaRepository pedidoVendaRepository;

    public PedidoVendaService(PedidoVendaRepository pedidoVendaRepository) {
        this.pedidoVendaRepository = pedidoVendaRepository;
    }

    @Transactional
    public PedidoVendaResponseDTO criar(PedidoVendaRequestDTO dto) {
        PedidoVenda pedido = new PedidoVenda();
        atualizarDados(pedido, dto);
        pedido.setStatus(Status.PENDENTE);
        pedido.setDataCriacao(LocalDateTime.now());
        return toDTO(pedidoVendaRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoVendaResponseDTO> listar() {
        return pedidoVendaRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public PedidoVendaResponseDTO buscarPorId(Long id) {
        return toDTO(buscarPedido(id));
    }

    @Transactional
    public PedidoVendaResponseDTO atualizar(Long id, PedidoVendaRequestDTO dto) {
        PedidoVenda pedido = buscarPedido(id);
        Status statusAtual = pedido.getStatus();
        atualizarDados(pedido, dto);
        pedido.setStatus(dto.status() == null ? statusAtual : dto.status());
        return toDTO(pedidoVendaRepository.save(pedido));
    }

    @Transactional
    public void excluir(Long id) {
        pedidoVendaRepository.delete(buscarPedido(id));
    }

    private PedidoVenda buscarPedido(Long id) {
        return pedidoVendaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido de venda não encontrado."));
    }

    private void atualizarDados(PedidoVenda pedido, PedidoVendaRequestDTO dto) {
        pedido.setClienteId(dto.clienteId());

        List<PedidoVendaItem> itens = dto.itens().stream()
                .map(this::criarItem)
                .toList();
        pedido.substituirItens(itens);

        BigDecimal total = BigDecimal.ZERO;
        for (PedidoVendaItem item : itens) {
            total = total.add(item.getSubtotal());
        }
        pedido.setValorTotal(total);
    }

    private PedidoVendaItem criarItem(PedidoVendaItemRequestDTO dto) {
        PedidoVendaItem item = new PedidoVendaItem();
        item.setSubtotal(dto.precoUnitario().multiply(BigDecimal.valueOf(dto.quantidade())));
        item.setQuantidade(dto.quantidade());
        item.setProdutoId(dto.produtoId());
        item.setPrecoUnitario(dto.precoUnitario());
        return item;
    }

    private PedidoVendaResponseDTO toDTO(PedidoVenda pedido) {
        List<PedidoVendaItemResponseDTO> itens = pedido.getItens().stream()
                .map(item -> new PedidoVendaItemResponseDTO(
                        item.getId(),
                        item.getProdutoId(),
                        item.getQuantidade(),
                        item.getPrecoUnitario(),
                        item.getSubtotal()
                ))
                .toList();

        return new PedidoVendaResponseDTO(
                pedido.getId(),
                pedido.getClienteId(),
                pedido.getDataCriacao(),
                pedido.getStatus(),
                itens,
                pedido.getValorTotal()
        );
    }
}