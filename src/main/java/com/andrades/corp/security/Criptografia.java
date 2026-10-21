package com.andrades.corp.security;

import org.springframework.stereotype.Component;

@Component
public class Criptografia {
    private final int MIN = 32;
    private final int MAX = 126;
    private final int TAMANHO = MAX - MIN + 1;


    public String criptografar(String texto, int chave) {
        StringBuilder sb = new StringBuilder();

        for (char c : texto.toCharArray()) {
            if (c < MIN || c > MAX) {
                throw new IllegalArgumentException("Caractere não suportado: " + c);
            }
            int movido = Math.floorMod(c - MIN + chave, TAMANHO) + MIN;
            sb.append(String.format("%03d", movido));
        }

        return sb.toString();
    }

    public String descriptografar(String texto, int chave) {
        if (texto.length() % 3 != 0) {
            throw new IllegalArgumentException("Texto criptografado inválido");
        }

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < texto.length(); i += 3) {
            int numero = Integer.parseInt(texto.substring(i, i+3));
            int original = Math.floorMod(numero - MIN - chave, TAMANHO) + MIN;
            sb.append((char) original);
        }

        return sb.toString();
    }
}
