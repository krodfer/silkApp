package com.example.ufabcirco.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public enum OrdenacaoMovimentos {
    DIFICULDADE(porTipoDecrescente().thenComparing(
            Comparator.comparingDouble(Movimento::getMediaDificuldade).reversed())),
    ALFABETICA_TOTAL(porNome()),
    ALFABETICA_POR_BLOCOS(porTipoDecrescente().thenComparing(porNome()));

    private final Comparator<Movimento> comparador;

    OrdenacaoMovimentos(Comparator<Movimento> comparador) {
        this.comparador = comparador;
    }

    private static Comparator<Movimento> porTipoDecrescente() {
        return Comparator.comparingInt((Movimento m) -> m.getTipo().getCodigo()).reversed();
    }

    private static Comparator<Movimento> porNome() {
        return (a, b) -> a.getNome().compareToIgnoreCase(b.getNome());
    }

    public List<Movimento> ordenar(List<Movimento> movimentos) {
        List<Movimento> copia = new ArrayList<>(movimentos);
        Collections.sort(copia, comparador);
        return copia;
    }

    public static List<Movimento> filtrarPorNome(List<Movimento> movimentos, String trecho) {
        if (trecho == null || trecho.trim().isEmpty()) {
            return new ArrayList<>(movimentos);
        }
        String procurado = trecho.trim().toLowerCase(Locale.ROOT);
        List<Movimento> filtrados = new ArrayList<>();
        for (Movimento movimento : movimentos) {
            if (movimento.getNome().toLowerCase(Locale.ROOT).contains(procurado)) {
                filtrados.add(movimento);
            }
        }
        return filtrados;
    }
}
