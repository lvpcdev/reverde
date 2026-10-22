package com.andrades.corp.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido_venda")
public class PedidoVenda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pessoa_id", nullable = false)
    private Pessoa pessoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDENTE;

    @OneToMany(mappedBy = "pedidoVenda", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PedidoVendaItem> itens = new ArrayList<>();

    @Column(nullable = false)
    private BigDecimal valorTotal;

    public PedidoVenda() {
    }

    public PedidoVenda(Long id, Pessoa pessoa, Usuario usuario, LocalDateTime dataCriacao, Status status, BigDecimal valorTotal) {
        this.id = id;
        this.pessoa = pessoa;
        this.usuario = usuario;
        this.dataCriacao = dataCriacao;
        this.status = status;
        this.valorTotal = valorTotal;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Pessoa getPessoa() {
        return pessoa;
    }

    public void setPessoa(Pessoa pessoa) {
        this.pessoa = pessoa;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public List<PedidoVendaItem> getItens() {
        return itens;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public void adicionarItem(PedidoVendaItem item) {
        itens.add(item);
        item.setPedidoVenda(this);
    }


    public void substituirItens(List<PedidoVendaItem> novosItens) {
        itens.clear();
        for (PedidoVendaItem item : novosItens) {
            adicionarItem(item);
        }
    }

    public enum Status {
        PENDENTE,
        PAGO,
        CANCELADO,
        ENVIADO,
        ENTREGUE;

        public boolean podeIrPara(Status proximo) {
            if (proximo == this) return true;

            return switch (this) {
                case PENDENTE -> proximo == PAGO || proximo == CANCELADO;
                case PAGO -> proximo == ENVIADO || proximo == ENTREGUE || proximo == CANCELADO;
                case ENVIADO -> proximo == ENTREGUE || proximo == CANCELADO;
                case ENTREGUE -> proximo == CANCELADO;
                case CANCELADO -> false;
            };
        }
    }
}