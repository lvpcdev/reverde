package com.andrades.corp.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tb_pedido_venda")
public class PedidoVendaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID clienteId;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPedido status;

    @OneToMany(mappedBy = "pedidoVenda", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedidoVendaEntity> itens = new ArrayList<>();

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;

    public PedidoVendaEntity() {
    }

    public PedidoVendaEntity(UUID id, UUID clienteId, LocalDateTime dataCriacao, StatusPedido status, List<ItemPedidoVendaEntity> itens, BigDecimal valorTotal) {
        this.id = id;
        this.clienteId = clienteId;
        this.dataCriacao = dataCriacao;
        this.status = status;
        this.itens = itens;
        this.valorTotal = valorTotal;
    }

    @PrePersist
    public void prePersist() {
        this.dataCriacao = LocalDateTime.now();
        if (this.status == null) {
            this.status = StatusPedido.PENDENTE;
        }
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getClienteId() {
        return clienteId;
    }

    public void setClienteId(UUID clienteId) {
        this.clienteId = clienteId;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public void setStatus(StatusPedido status) {
        this.status = status;
    }

    public List<ItemPedidoVendaEntity> getItens() {
        return itens;
    }

    public void setItens(List<ItemPedidoVendaEntity> itens) {
        this.itens = itens;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public void adicionarItem(ItemPedidoVendaEntity item) {
        itens.add(item);
        item.setPedidoVenda(this);
    }

    public void removerItem(ItemPedidoVendaEntity item) {
        itens.remove(item);
        item.setPedidoVenda(null);
    }
}