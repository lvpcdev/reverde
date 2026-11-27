package com.andrades.corp.entities;

import com.andrades.corp.enums.Perfil;
import com.andrades.corp.exceptions.TransicaoInvalidaException;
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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20) default 'FUNCIONARIO'")
    private Perfil perfil;

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean contaDoSistema;

    public Usuario() {
        perfil = Perfil.FUNCIONARIO;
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

    public Perfil getPerfil() {
        return perfil;
    }

    public void alterarPerfil(Perfil novoPerfil) {
        if (contaDoSistema) throw new TransicaoInvalidaException("O perfil da conta padrão do sistema não pode ser alterado.");
        if (!estaAtivo()) throw new TransicaoInvalidaException("Não é possível alterar o perfil de uma conta inativa.");
        if (perfil == novoPerfil) throw new TransicaoInvalidaException("O usuário já possui esse perfil.");
        perfil = novoPerfil;
    }

    public boolean isContaDoSistema() {
        return contaDoSistema;
    }

    public void setContaDoSistema(boolean contaDoSistema) {
        this.contaDoSistema = contaDoSistema;
    }

    @Override
    protected void limparDadosPessoais() {
        cpf = "ANON-" + id;
        nome = "ANONIMIZADO";
        telefone = null;
        senha = "ANON-" + id;
    }

    @Override
    public void inativar() {
        if (contaDoSistema) throw new TransicaoInvalidaException("A conta padrão do sistema não pode ser inativada.");
        super.inativar();
    }

    @Override
    public void anonimizar() {
        if (contaDoSistema) throw new TransicaoInvalidaException("A conta padrão do sistema não pode ser anonimizada.");
        super.anonimizar();
    }

    @Override
    public void exigirAtivo() {
        if (!estaAtivo()) throw new TransicaoInvalidaException("O usuário está inativo e não pode ser usado em novos pedidos.");
    }
}
