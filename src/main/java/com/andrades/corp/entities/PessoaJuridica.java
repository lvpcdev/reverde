package com.andrades.corp.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.br.CNPJ;

@Entity
@Table(name = "pessoa_juridica")
public class PessoaJuridica extends Pessoa {
    @Column(unique = true, nullable = false)
    @NotBlank(message = "CNPJ é obrigatório.")
    @CNPJ(message = "CNPJ está inválido.")
    private String cnpj;
    @Column(nullable = false)
    @NotBlank(message = "A razão social é obrigatória.")
    private String razaoSocial;

    public PessoaJuridica(Long codigo, String nome, String telefone, String endereco, String cnpj, String razaoSocial) {
        super(codigo, nome, telefone, endereco);
        this.cnpj = cnpj;
        this.razaoSocial = razaoSocial;
    }

    public PessoaJuridica() {

    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }
}
