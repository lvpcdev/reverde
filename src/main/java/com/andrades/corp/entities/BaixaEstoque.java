package com.andrades.corp.entities;

import com.andrades.corp.enums.StatusBaixa;
import com.andrades.corp.exceptions.TransicaoInvalidaException;
import jakarta.persistence.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Entity
@Table(name = "baixa_estoque")
public class BaixaEstoque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "residuo_id", nullable = false)
    private Residuo residuo;

    @Column(nullable = false)
    private Integer quantidade;

    @Column(nullable = false)
    private String observacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusBaixa status = StatusBaixa.PENDENTE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "criada_por_id", nullable = false)
    private Usuario criadaPor;

    @Column(nullable = false)
    private LocalDateTime dataCriacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "editada_por_id")
    private Usuario editadaPor;

    private LocalDateTime dataEdicao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aprovada_por_id")
    private Usuario aprovadaPor;

    private LocalDateTime dataAprovacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cancelada_por_id")
    private Usuario canceladaPor;

    private LocalDateTime dataCancelamento;

    private Integer saldoAnterior;

    private Integer saldoPosterior;

    public BaixaEstoque() {
    }

    public Long getId() {
        return id;
    }

    public Residuo getResiduo() {
        return residuo;
    }

    public void setResiduo(Residuo residuo) {
        this.residuo = residuo;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public StatusBaixa getStatus() {
        return status;
    }

    public Usuario getCriadaPor() {
        return criadaPor;
    }

    public void setCriadaPor(Usuario criadaPor) {
        this.criadaPor = criadaPor;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public Usuario getEditadaPor() {
        return editadaPor;
    }

    public LocalDateTime getDataEdicao() {
        return dataEdicao;
    }

    public Usuario getAprovadaPor() {
        return aprovadaPor;
    }

    public LocalDateTime getDataAprovacao() {
        return dataAprovacao;
    }

    public Usuario getCanceladaPor() {
        return canceladaPor;
    }

    public LocalDateTime getDataCancelamento() {
        return dataCancelamento;
    }

    public Integer getSaldoAnterior() {
        return saldoAnterior;
    }

    public Integer getSaldoPosterior() {
        return saldoPosterior;
    }

    public boolean estaPendente() {
        return status == StatusBaixa.PENDENTE;
    }

    public void conferirEstoque() {
        if (quantidade > residuo.getQuantidade())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Estoque insuficiente.");
    }

    public void editar(Integer quantidade, String observacao, Usuario usuario, LocalDateTime momento) {
        exigirPendente("Só é possível editar baixas pendentes.");
        residuo.exigirAtivo();
        this.quantidade = quantidade;
        this.observacao = observacao;
        conferirEstoque();
        editadaPor = usuario;
        dataEdicao = momento;
    }

    public void aprovar(Usuario usuario, LocalDateTime momento) {
        exigirTransicao(StatusBaixa.APROVADO, "Só é possível aprovar baixas pendentes.");
        residuo.exigirAtivo();
        conferirEstoque();

        Integer saldo = residuo.getQuantidade();
        residuo.removerEstoque(quantidade);

        saldoAnterior = saldo;
        saldoPosterior = residuo.getQuantidade();
        aprovadaPor = usuario;
        dataAprovacao = momento;
        status = StatusBaixa.APROVADO;
    }

    public void cancelar(Usuario usuario, LocalDateTime momento) {
        exigirTransicao(StatusBaixa.CANCELADO, "Só é possível cancelar baixas aprovadas.");
        residuo.adicionarEstoque(quantidade);
        canceladaPor = usuario;
        dataCancelamento = momento;
        status = StatusBaixa.CANCELADO;
    }

    public void exigirRemovivel() {
        exigirPendente("Só é possível remover baixas pendentes.");
    }

    private void exigirPendente(String mensagem) {
        if (!estaPendente()) throw new TransicaoInvalidaException(mensagem);
    }

    private void exigirTransicao(StatusBaixa proximo, String mensagem) {
        if (!status.podeIrPara(proximo)) throw new TransicaoInvalidaException(mensagem);
    }
}
