package com.andrades.corp.service;

import com.andrades.corp.dto.ItemPedidoVendaDTO;
import com.andrades.corp.dto.PedidoVendaDTO;
import com.andrades.corp.entities.ItemPedidoVendaEntity;
import com.andrades.corp.entities.PedidoVendaEntity;
import com.andrades.corp.repository.PedidoVendaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class PedidoVendaService {

    private final PedidoVendaRepository pedidoVendaRepository;

    public PedidoVendaService(PedidoVendaRepository pedidoVendaRepository) {
        this.pedidoVendaRepository = pedidoVendaRepository;
    }

    @Transactional
    public PedidoVendaDTO salvar(PedidoVendaDTO dto) {
        PedidoVendaEntity entity = dtoToEntity(dto);
        entity = pedidoVendaRepository.save(entity);
        return entityToDto(entity);
    }

    @Transactional(readOnly = true)
    public PedidoVendaDTO buscarPorId(UUID id) {
        PedidoVendaEntity entity = pedidoVendaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pedido de Venda nao encontrado"));
        return entityToDto(entity);
    }

    @Transactional(readOnly = true)
    public Page<PedidoVendaDTO> listarTodos(Pageable pageable) {
        return pedidoVendaRepository.findAll(pageable)
                .map(this::entityToDto);
    }

    @Transactional
    public PedidoVendaDTO atualizar(UUID id, PedidoVendaDTO dto) {
        PedidoVendaEntity entity = pedidoVendaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pedido de Venda nao encontrado"));

        entity.setClienteId(dto.clienteId());
        if (dto.status() != null) {
            entity.setStatus(dto.status());
        }

        entity.getItens().clear();
        if (dto.itens() != null) {
            for (ItemPedidoVendaDTO itemDto : dto.itens()) {
                ItemPedidoVendaEntity itemEntity = itemDtoToEntity(itemDto);
                entity.adicionarItem(itemEntity);
            }
        }

        entity.setValorTotal(dto.valorTotal());
        entity = pedidoVendaRepository.save(entity);
        return entityToDto(entity);
    }

    @Transactional
    public void deletar(UUID id) {
        if (!pedidoVendaRepository.existsById(id)) {
            throw new EntityNotFoundException("Pedido de Venda nao encontrado");
        }
        pedidoVendaRepository.deleteById(id);
    }

    private PedidoVendaEntity dtoToEntity(PedidoVendaDTO dto) {
        PedidoVendaEntity entity = new PedidoVendaEntity();
        entity.setId(dto.id());
        entity.setClienteId(dto.clienteId());
        entity.setStatus(dto.status());
        entity.setValorTotal(dto.valorTotal());

        if (dto.itens() != null) {
            for (ItemPedidoVendaDTO itemDto : dto.itens()) {
                ItemPedidoVendaEntity itemEntity = itemDtoToEntity(itemDto);
                entity.adicionarItem(itemEntity);
            }
        }

        return entity;
    }

    private ItemPedidoVendaEntity itemDtoToEntity(ItemPedidoVendaDTO dto) {
        ItemPedidoVendaEntity entity = new ItemPedidoVendaEntity();
        entity.setId(dto.id());
        entity.setProdutoId(dto.produtoId());
        entity.setQuantidade(dto.quantidade());
        entity.setPrecoUnitario(dto.precoUnitario());

        if (dto.quantidade() != null && dto.precoUnitario() != null) {
            entity.setSubtotal(dto.precoUnitario().multiply(BigDecimal.valueOf(dto.quantidade())));
        } else {
            entity.setSubtotal(dto.subtotal());
        }

        return entity;
    }

    private PedidoVendaDTO entityToDto(PedidoVendaEntity entity) {
        List<ItemPedidoVendaDTO> itensDto = entity.getItens().stream()
                .map(this::itemEntityToDto)
                .toList();

        return new PedidoVendaDTO(
                entity.getId(),
                entity.getClienteId(),
                entity.getDataCriacao(),
                entity.getStatus(),
                itensDto,
                entity.getValorTotal()
        );
    }

    private ItemPedidoVendaDTO itemEntityToDto(ItemPedidoVendaEntity entity) {
        return new ItemPedidoVendaDTO(
                entity.getId(),
                entity.getProdutoId(),
                entity.getQuantidade(),
                entity.getPrecoUnitario(),
                entity.getSubtotal()
        );
    }
}