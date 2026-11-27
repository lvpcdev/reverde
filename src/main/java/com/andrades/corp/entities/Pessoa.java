package com.andrades.corp.entities;

import com.andrades.corp.exceptions.TransicaoInvalidaException;
import jakarta.persistence.*;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Pessoa extends EntidadeComSituacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    @Column(nullable = false)
    protected String nome;

    @Column(nullable = false)
    protected String telefone;

    @Column(nullable = false)
    protected String endereco;

    @Column(nullable = false)
    protected String senha;

    protected Pessoa() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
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

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    @Override
    public void exigirAtivo() {
        if (!estaAtivo()) throw new TransicaoInvalidaException("A pessoa está inativa e não pode ser usada em novos pedidos.");
    }
}
