package com.andrades.corp.entities;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido_coleta")
public class PedidoColeta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pessoa_id", nullable = false)
    private Pessoa pessoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDate dataDesejada;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDENTE;

    @OneToMany(mappedBy = "pedidoColeta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PedidoColetaItem> itens = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ponto_coleta_id", nullable = false)
    private PontoColeta pontoColeta;

    public PedidoColeta() {
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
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

    public LocalDate getDataDesejada() {
        return dataDesejada;
    }

    public void setDataDesejada(LocalDate dataDesejada) {
        this.dataDesejada = dataDesejada;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public List<PedidoColetaItem> getItens() {
        return itens;
    }

    public PontoColeta getPontoColeta() {
        return pontoColeta;
    }

    public void setPontoColeta(PontoColeta pontoColeta) {
        this.pontoColeta = pontoColeta;
    }

    public void substituirItens(List<PedidoColetaItem> novosItens) {
        itens.clear();
        for (PedidoColetaItem item : novosItens) {
            item.setPedidoColeta(this);
            itens.add(item);
        }
    }

    public enum Status {
        PENDENTE,
        AGENDADO,
        CONCLUIDO,
        CANCELADO;

        public boolean podeIrPara(Status proximo) {
            if (proximo == this) return true;

            return switch (this) {
                case PENDENTE -> proximo == AGENDADO || proximo == CONCLUIDO || proximo == CANCELADO;
                case AGENDADO -> proximo == CONCLUIDO || proximo == CANCELADO;
                case CONCLUIDO -> proximo == CANCELADO;
                case CANCELADO -> false;
            };
        }
    }
}
