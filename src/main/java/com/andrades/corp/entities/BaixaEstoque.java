package com.andrades.corp.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

@Entity
@Immutable
@Table(name = "baixa_estoque")
public class BaixaEstoque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "residuo_id", nullable = false, updatable = false)
    private Residuo residuo;

    @Column(nullable = false, updatable = false)
    private Integer quantidade;

    @Column(nullable = false, updatable = false, length = 255)
    private String observacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "realizada_por_id", nullable = false, updatable = false)
    private Usuario realizadaPor;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false, updatable = false)
    private Integer saldoAnterior;

    @Column(nullable = false, updatable = false)
    private Integer saldoPosterior;

    protected BaixaEstoque() {
    }

    public BaixaEstoque(Residuo residuo, Integer quantidade, String observacao, Usuario realizadaPor, LocalDateTime dataHora, Integer saldoAnterior, Integer saldoPosterior) {
        this.residuo = residuo;
        this.quantidade = quantidade;
        this.observacao = observacao;
        this.realizadaPor = realizadaPor;
        this.dataHora = dataHora;
        this.saldoAnterior = saldoAnterior;
        this.saldoPosterior = saldoPosterior;
    }

    public Long getId() {
        return id;
    }

    public Residuo getResiduo() {
        return residuo;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public String getObservacao() {
        return observacao;
    }

    public Usuario getRealizadaPor() {
        return realizadaPor;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public Integer getSaldoAnterior() {
        return saldoAnterior;
    }

    public Integer getSaldoPosterior() {
        return saldoPosterior;
    }
}
