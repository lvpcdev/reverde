package com.andrades.corp.utils;

import org.junit.jupiter.api.Test;

import java.util.List;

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


    @Test
    void verificandoEmOrdem() {
        ArvoreAVL<Integer> arvore = new ArvoreAVL<>();

        List<Integer> lista = arvore.emOrdem();

        assertTrue(lista.isEmpty());

        arvore.inserir(1);
        arvore.inserir(10);
        arvore.inserir(2);
        arvore.inserir(15);
        arvore.inserir(12);


        lista = arvore.emOrdem();
        assertEquals(List.of(1, 2, 10, 12, 15), lista);

        assertEquals(List.of(12, 15), arvore.emOrdem(n -> n > 10));

    }

}