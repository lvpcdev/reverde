package com.andrades.corp.entities;

import com.andrades.corp.enums.Categoria;
import com.andrades.corp.exceptions.TransicaoInvalidaException;
import jakarta.persistence.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Entity
@Table(name = "residuo_eletronico")
public class Residuo  extends EntidadeComSituacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private Integer quantidade = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categoria categoria;

    public Residuo() {
    }

    public Long getId() {
        return id;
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

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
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

    @Override
    public void exigirAtivo() {
        if (!estaAtivo()) throw new TransicaoInvalidaException("O resíduo está inativo e não pode ser usado em novos pedidos.");
    }
}