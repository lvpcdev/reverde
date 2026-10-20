package com.andrades.corp.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.br.CPF;

import java.time.LocalDate;

@Entity
@Table(name = "pessoa_fisica")
public class PessoaFisica extends Pessoa {

    @Column(unique = true, nullable = false)
    @NotBlank(message = "CPF é obrigatório.")
    @CPF(message = "CPF inválido.")
    private String cpf;
    private LocalDate dataNascimento;

    public PessoaFisica(Long codigo, String nome, String telefone, String endereco, String cpf, LocalDate dataNascimento) {
        super(codigo, nome, telefone, endereco);
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
    }

    public PessoaFisica() {
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }
}
