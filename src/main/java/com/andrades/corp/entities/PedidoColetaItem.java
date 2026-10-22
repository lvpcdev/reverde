package com.andrades.corp.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "pedido_coleta_item")
public class PedidoColetaItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "residuo_id", nullable = false)
    private Residuo residuo;

    @Column(nullable = false)
    private Integer quantidade;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_coleta_id", nullable = false)
    private PedidoColeta pedidoColeta;

    public PedidoColetaItem() {
    }

    public PedidoColetaItem(Long id, Residuo residuo, Integer quantidade, PedidoColeta pedidoColeta) {
        this.id = id;
        this.residuo = residuo;
        this.quantidade = quantidade;
        this.pedidoColeta = pedidoColeta;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public PedidoColeta getPedidoColeta() {
        return pedidoColeta;
    }

    public void setPedidoColeta(PedidoColeta pedidoColeta) {
        this.pedidoColeta = pedidoColeta;
    }

    public Residuo getResiduo() {
        return residuo;
    }

    public void setResiduo(Residuo residuo) {
        this.residuo = residuo;
    }
}
