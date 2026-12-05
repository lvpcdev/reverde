package com.andrades.corp.entities;

import com.andrades.corp.exceptions.TransicaoInvalidaException;
import jakarta.persistence.*;

@Entity
@Table(name = "ponto_coleta")
public class PontoColeta extends EntidadeComSituacao implements Comparable<PontoColeta>{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (unique = true,nullable = false)
    private String nome;

    @Column (nullable = false)
    private String endereco;

    public PontoColeta(){

    }

    //Getters
    public Long getId(){
        return id;
    }
    public String getNome(){
        return nome;
    }
    public String getEndereco(){
        return endereco;
    }

    //Setters
    public void setId(Long id){
        this.id = id;
    }
    public void setNome(String nome) {
        this.nome = nome;
    }
    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    @Override
    public int compareTo(PontoColeta o) {
        return nome.compareToIgnoreCase(o.nome);
    }

    @Override
    public void exigirAtivo() {
        if (!estaAtivo()) throw new TransicaoInvalidaException("O ponto de coleta está inativo e não pode ser usado em novos pedidos.");
    }
}
