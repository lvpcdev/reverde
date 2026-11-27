package com.andrades.corp.entities;

import com.andrades.corp.enums.Situacao;
import com.andrades.corp.exceptions.TransicaoInvalidaException;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class EntidadeComSituacao {
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20) default 'ATIVO'")
    private Situacao situacao;

    public EntidadeComSituacao() {
        this.situacao = Situacao.ATIVO;
    }

    public Situacao getSituacao() {
        return situacao;
    }

    public boolean estaAtivo() {
        return situacao == Situacao.ATIVO;
    }

    public void anonimizar() {
        limparDadosPessoais();
        situacao = Situacao.ANONIMIZADO;
    }

    protected void limparDadosPessoais() {
        throw new TransicaoInvalidaException("Esta entidade não possui dados pessoais para anonimizar.");
    }

    public void inativar() {
        if (situacao.podeIrPara(Situacao.INATIVO)) {
            situacao = Situacao.INATIVO;
        } else {
            throw new TransicaoInvalidaException("Não é possível inativar um registro anonimizado.");
        }
    }

    public void reativar() {
        if (situacao.podeIrPara(Situacao.ATIVO)) {
            situacao = Situacao.ATIVO;
        } else {
            throw new TransicaoInvalidaException("Não é possível reativar um registro anonimizado.");
        }
    }

    public abstract void exigirAtivo();
}
