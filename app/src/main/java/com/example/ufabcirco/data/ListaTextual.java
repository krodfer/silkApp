package com.example.ufabcirco.data;

import java.util.ArrayList;
import java.util.List;

public final class ListaTextual {
    private ListaTextual() {
    }

    public static List<String> lerTextos(String celula) {
        List<String> itens = new ArrayList<>();
        if (celula == null) {
            return itens;
        }
        String semColchetes = celula.replace("[", "").replace("]", "").trim();
        if (semColchetes.isEmpty()) {
            return itens;
        }
        for (String parte : semColchetes.split(",")) {
            String item = parte.trim();
            if (!item.isEmpty()) {
                itens.add(item);
            }
        }
        return itens;
    }

    public static List<Integer> lerInteiros(String celula) {
        List<Integer> numeros = new ArrayList<>();
        for (String item : lerTextos(celula)) {
            try {
                numeros.add(Integer.parseInt(item));
            } catch (NumberFormatException ignorado) {
            }
        }
        return numeros;
    }

    public static String formatar(List<?> itens) {
        return itens.toString();
    }
}
