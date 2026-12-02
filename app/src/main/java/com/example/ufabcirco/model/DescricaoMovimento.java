package com.example.ufabcirco.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class DescricaoMovimento {
    private static final String[] TITULOS_DAS_SECOES = {"Montagem", "Desmontagem", "Dicas"};

    public static final class Secao {
        private final String titulo;
        private final List<String> linhas;

        Secao(String titulo, List<String> linhas) {
            this.titulo = titulo;
            this.linhas = Collections.unmodifiableList(linhas);
        }

        public String getTitulo() {
            return titulo;
        }
        public List<String> getLinhas() {
            return linhas;
        }
    }

    private final List<Secao> secoes;

    private DescricaoMovimento(List<Secao> secoes) {
        this.secoes = Collections.unmodifiableList(secoes);
    }

    public static DescricaoMovimento deTexto(String texto) {
        List<Secao> encontradas = new ArrayList<>();
        if (texto != null) {
            for (String titulo : TITULOS_DAS_SECOES) {
                Pattern padrao = Pattern.compile(
                        "\\$" + Pattern.quote(titulo) + "\\$(.*?)(?=\\$|$)", Pattern.DOTALL);
                Matcher matcher = padrao.matcher(texto);
                if (matcher.find()) {
                    encontradas.add(new Secao(titulo, linhasNaoVazias(matcher.group(1))));
                }
            }
        }
        return new DescricaoMovimento(encontradas);
    }

    private static List<String> linhasNaoVazias(String conteudo) {
        List<String> linhas = new ArrayList<>();
        for (String linha : conteudo.trim().split("\n")) {
            if (!linha.trim().isEmpty()) {
                linhas.add(linha.trim());
            }
        }
        return linhas;
    }

    public List<Secao> getSecoes() {
        return secoes;
    }

    public boolean isVazia() {
        return secoes.isEmpty();
    }
}
