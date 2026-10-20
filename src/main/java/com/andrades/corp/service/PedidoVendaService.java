package com.andrades.corp.service;

import com.andrades.corp.dto.PedidoVendaDTO.*;
import com.andrades.corp.entities.*;
import com.andrades.corp.entities.PedidoVenda.Status;
import com.andrades.corp.repository.PedidoVendaRepository;
import com.andrades.corp.repository.ResiduoRepository;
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
    private final ResiduoRepository residuoRepository;

    public PedidoVendaService(PedidoVendaRepository pedidoVendaRepository, ResiduoRepository residuoRepository) {
        this.pedidoVendaRepository = pedidoVendaRepository;
        this.residuoRepository = residuoRepository;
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

        if (!statusAtual.podeIrPara(dto.status()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, String.format("Não é possível mudar o status de %s para %s.", statusAtual, dto.status()));

        atualizarDados(pedido, dto);
        pedido.setStatus(dto.status() == null ? statusAtual : dto.status());
        aplicarEstoque(pedido, statusAtual, dto.status());
        return toDTO(pedidoVendaRepository.save(pedido));
    }

    @Transactional
    public void excluir(Long id) {
        pedidoVendaRepository.delete(buscarPedido(id));
    }

    private void aplicarEstoque(PedidoVenda pedidoVenda, PedidoVenda.Status statusAntes, PedidoVenda.Status statusDepois) {
        if (!statusAntes.equals(Status.ENTREGUE) && statusDepois.equals(Status.ENTREGUE)) {
            for (PedidoVendaItem item : pedidoVenda.getItens()) {
                item.getResiduo().removerEstoque(item.getQuantidade());
            }
            return;
        }

        if (statusAntes.equals(Status.ENTREGUE) && statusDepois.equals(PedidoVenda.Status.CANCELADO)) {
            for (PedidoVendaItem item : pedidoVenda.getItens()) {
                item.getResiduo().adicionarEstoque(item.getQuantidade());
            }
        }
    }


    private PedidoVenda buscarPedido(Long id) {
        return pedidoVendaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido de venda não encontrado."));
    }

    private Residuo buscarResiduo(Long id) {
        return residuoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resíduo não encontrado."));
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
        item.setResiduo(buscarResiduo(dto.residuoId()));
        item.setPrecoUnitario(dto.precoUnitario());
        return item;
    }

    private PedidoVendaResponseDTO toDTO(PedidoVenda pedido) {
        List<PedidoVendaItemResponseDTO> itens = pedido.getItens().stream()
                .map(item -> new PedidoVendaItemResponseDTO(
                        item.getId(),
                        item.getResiduo().getId(),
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