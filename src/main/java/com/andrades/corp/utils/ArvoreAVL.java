package com.andrades.corp.utils;

import com.andrades.corp.exceptions.ElementoDuplicadoException;
import com.andrades.corp.exceptions.ElementoNaoEncontradoException;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class ArvoreAVL<T extends Comparable<T>> {
    private No<T> raiz;

    public void inserir(T valor) {
        raiz =  inserir(raiz, valor);
    }

    private No<T> inserir(No<T> no, T valor) {
        if (no == null) {
            return new No<>(valor);
        }

        int comparacao = valor.compareTo(no.getValor());
        if (comparacao > 0) {
            no.setDireita(inserir(no.getDireita(), valor));
        } else if (comparacao < 0){
            no.setEsquerda(inserir(no.getEsquerda(), valor));
        } else {
            throw new ElementoDuplicadoException("Não se pode inserir um elemento já cadastrado");
        }

        return balancear(no);
    }

    public T buscar(T valor) {
        return buscar(raiz, valor);
    }

    private T buscar(No<T> no, T valor) {
        if (no == null) throw new ElementoNaoEncontradoException("Elemento não encontrado");

        int comparacao = valor.compareTo(no.getValor());
        if (comparacao > 0) {
            return buscar(no.getDireita(), valor);
        } else if (comparacao < 0) {
            return buscar(no.getEsquerda(), valor);
        } else {
            return no.getValor();
        }
    }

    public int altura() {
        return altura(raiz);
    }

    public List<T> emOrdem() {
        return emOrdem(valor -> true);
    }

    public List<T> emOrdem(Predicate<T> filtro) {
        List<T> elementos = new ArrayList<>();
        emOrdem(raiz, elementos, filtro);
        return elementos;
    }

    private void emOrdem(No<T> no, List<T> lista, Predicate<T> filtro) {
        if (no == null) return;
        emOrdem(no.getEsquerda(), lista, filtro);
        if (filtro.test(no.getValor())) {
            lista.add(no.getValor());
        }
        emOrdem(no.getDireita(), lista, filtro);
    }

    private int altura(No<T> no) {
        if (no == null) return -1;
        return no.getAltura();
    }

    private int fatorBalanceamento(No<T> no) {
        if (no == null) return 0;
        return altura(no.getEsquerda()) - altura(no.getDireita());
    }

    private void atualizarAltura(No<T> no) {
        no.setAltura(1 + Math.max(altura(no.getEsquerda()), altura(no.getDireita())));
    }

    private No<T> rotacaoDireita(No<T> no) {
        No<T> pivo = no.getEsquerda();
        No<T> orfao = pivo.getDireita();

        pivo.setDireita(no);
        no.setEsquerda(orfao);

        atualizarAltura(no);
        atualizarAltura(pivo);

        return pivo;
    }

    private No<T> rotacaoEsquerda(No<T> no) {
        No<T> pivo = no.getDireita();
        No<T> orfao = pivo.getEsquerda();

        pivo.setEsquerda(no);
        no.setDireita(orfao);

        atualizarAltura(no);
        atualizarAltura(pivo);

        return pivo;
    }

    private No<T> balancear(No<T> no) {
        atualizarAltura(no);
        int fb = fatorBalanceamento(no);
        if (fb > 1) {
            if (fatorBalanceamento(no.getEsquerda()) < 0) {
                no.setEsquerda(rotacaoEsquerda(no.getEsquerda()));
            }
            return rotacaoDireita(no);
        } else if (fb < -1) {
            if (fatorBalanceamento(no.getDireita()) > 0) {
                no.setDireita(rotacaoDireita(no.getDireita()));
            }
            return rotacaoEsquerda(no);
        }

        return no;
    }
}
