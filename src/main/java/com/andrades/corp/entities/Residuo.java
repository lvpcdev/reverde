package com.andrades.corp.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Entity
@Table(name = "residuo_eletronico")
public class Residuo  extends EntidadeComSituacao {

    @Id
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private Integer quantidade = 0;

    public Residuo(Long id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public Residuo() {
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

    public Integer getQuantidade() {
        return quantidade;
    }

    public void adicionarEstoque(Integer quantidade) {
        if (quantidade <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A quantidade deve ser maior que zero.");

        this.quantidade += quantidade;
    }

    public void removerEstoque(Integer quantidade) {
        if (quantidade <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A quantidade deve ser maior que zero.");

        if (quantidade > this.quantidade)
            throw new ResponseStatusException(HttpStatus.CONFLICT, String.format("Estoque insuficiente de %s: disponível %d, solicitado %d.", nome, this.quantidade, quantidade));

        this.quantidade -= quantidade;
    }
}
