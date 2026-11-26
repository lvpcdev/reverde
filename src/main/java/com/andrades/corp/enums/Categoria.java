package com.andrades.corp.enums;

public enum Categoria {
    COMPUTADORES_NOTEBOOKS("Computadores e notebooks"),
    CELULARES_TABLETS("Celulares e tablets"),
    CABOS_PERIFERICOS("Cabos e periféricos"),
    BATERIAS_PILHAS("Baterias e pilhas"),
    OUTROS("Outros eletrônicos");

    private final String descricao;

    Categoria(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}