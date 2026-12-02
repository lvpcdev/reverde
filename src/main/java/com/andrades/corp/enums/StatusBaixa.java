package com.andrades.corp.enums;

public enum StatusBaixa {
    PENDENTE,
    APROVADO,
    CANCELADO;

    public boolean podeIrPara(StatusBaixa proximo) {
        if (proximo == this) return true;

        return switch (this) {
            case PENDENTE -> proximo == APROVADO;
            case APROVADO -> proximo == CANCELADO;
            case CANCELADO -> false;
        };
    }
}
