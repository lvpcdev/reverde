package com.andrades.corp.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "usuario")
public class Usuario extends EntidadeComSituacao{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String cpf;

    @Column(nullable = false)
    private String nome;

    private String telefone;

    @Column(nullable = false)
    private String senha;

    public Usuario(Long id, String cpf, String nome, String telefone, String senha) {
        this.id = id;
        this.cpf = cpf;
        this.nome = nome;
        this.telefone = telefone;
        this.senha = senha;
    }

    public Usuario() {
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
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

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    protected void limparDadosPessoais() {
        cpf = "ANON-" + id;
        nome = "Usuário anonimizado";
        telefone = null;
        senha = "ANON-" + id;
    }
}
