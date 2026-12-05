package com.andrades.corp.enums;

public enum Situacao {
    ATIVO,
    INATIVO,
    ANONIMIZADO;

    public boolean podeIrPara(Situacao proximo) {
        if (proximo == this) return true;

        return switch (this) {
            case ATIVO -> proximo == INATIVO || proximo == ANONIMIZADO;
            case INATIVO -> proximo == ATIVO || proximo == ANONIMIZADO;
            case ANONIMIZADO -> false;
        };
    }
}
