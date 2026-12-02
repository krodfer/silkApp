package com.example.ufabcirco.ui.comum;

public final class PosicaoCircular {
    private PosicaoCircular() {
    }

    public static int contagemVirtual(int tamanhoReal) {
        return tamanhoReal == 0 ? 0 : Integer.MAX_VALUE;
    }

    public static int indiceReal(int posicaoVirtual, int tamanhoReal) {
        return posicaoVirtual % tamanhoReal;
    }

    public static int posicaoInicial(int tamanhoReal) {
        int meio = Integer.MAX_VALUE / 2;
        return meio - (meio % tamanhoReal);
    }

    public static boolean estaPertoDasPontas(int primeiraVisivel, int ultimaVisivel, int tamanhoReal) {
        int margem = tamanhoReal * 2;
        return primeiraVisivel < margem || ultimaVisivel > Integer.MAX_VALUE - margem;
    }

    public static int recentralizar(int posicaoAtual, int tamanhoReal) {
        return posicaoInicial(tamanhoReal) + indiceReal(Math.max(posicaoAtual, 0), tamanhoReal);
    }
}
