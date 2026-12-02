package com.example.ufabcirco.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class InfoPlanilha {
    private static final String MARCADOR_INSTRUTORES = "instrutores";
    private static final String PREFIXO_VERSAO = "versao";
    private static final int COLUNA_PADRAO_DA_VERSAO = 2;

    private final List<String> celulas;

    private InfoPlanilha(List<String> celulas) {
        this.celulas = Collections.unmodifiableList(new ArrayList<>(celulas));
    }

    public static InfoPlanilha deCelulas(List<String> celulas) {
        return new InfoPlanilha(celulas);
    }

    public static InfoPlanilha vazia() {
        return new InfoPlanilha(Collections.<String>emptyList());
    }

    public Set<String> getInstrutores() {
        Set<String> nomes = new LinkedHashSet<>();
        for (String celula : celulas) {
            if (celula.contains(MARCADOR_INSTRUTORES)) {
                String limpo = celula.replace(MARCADOR_INSTRUTORES + "[", "")
                        .replace("]", "").replace("\"", "");
                for (String nome : limpo.split(",")) {
                    if (!nome.trim().isEmpty()) {
                        nomes.add(nome.trim());
                    }
                }
            }
        }
        return nomes;
    }

    public String getVersaoRemota() {
        for (int i = 0; i < celulas.size(); i++) {
            String celula = celulas.get(i).trim();
            if (celula.startsWith(PREFIXO_VERSAO) || (i == COLUNA_PADRAO_DA_VERSAO && !celula.isEmpty())) {
                return celula.replace(PREFIXO_VERSAO, "").trim();
            }
        }
        return "";
    }

    public List<Object> paraLinha(String versaoDoApp) {
        if (celulas.isEmpty()) {
            return new ArrayList<Object>(Arrays.asList("Info!", MARCADOR_INSTRUTORES + "[]", versaoDoApp));
        }
        return new ArrayList<Object>(celulas);
    }

    @Override
    public boolean equals(Object outro) {
        return outro instanceof InfoPlanilha && celulas.equals(((InfoPlanilha) outro).celulas);
    }

    @Override
    public int hashCode() {
        return Objects.hash(celulas);
    }
}
