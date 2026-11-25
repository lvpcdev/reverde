package com.andrades.corp.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ArvoreAVLTest {

    @Test
    void inserirTresEmOrdemDeveManterAlturaDois() {
        ArvoreAVL<Integer> arvore = new ArvoreAVL<>();
        arvore.inserir(1);
        arvore.inserir(2);
        arvore.inserir(3);

        assertEquals(1, arvore.altura());
    }
}