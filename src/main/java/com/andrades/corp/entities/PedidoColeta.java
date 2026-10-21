package com.andrades.corp.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido_coleta")
public class PedidoColeta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nomeSolicitante;

    private String telefone;

    @Column(nullable = false)
    private String endereco;

    @Column(nullable = false)
    private LocalDate dataDesejada;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDENTE;

    @OneToMany(mappedBy = "pedidoColeta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PedidoColetaItem> itens = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomeSolicitante() {
        return nomeSolicitante;
    }

    public void setNomeSolicitante(String nomeSolicitante) {
        this.nomeSolicitante = nomeSolicitante;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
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
