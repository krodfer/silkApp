package com.example.ufabcirco.model;

public enum NivelDificuldade {
    BASICO("Básico"),
    FACIL("Fácil"),
    MEDIO("Médio"),
    DIFICIL("Difícil"),
    IMPOSSIVEL("Impossível");

    private final String rotulo;

    NivelDificuldade(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

    public static NivelDificuldade deMedia(double media) {
        if (media < 1.0) return BASICO;
        if (media < 2.0) return FACIL;
        if (media < 3.0) return MEDIO;
        if (media < 4.0) return DIFICIL;
        return IMPOSSIVEL;
    }
}
