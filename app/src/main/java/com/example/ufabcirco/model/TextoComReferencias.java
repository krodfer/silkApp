package com.example.ufabcirco.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TextoComReferencias {
    private static final Pattern REFERENCIA = Pattern.compile("%([^%]+)%");

    public static final class Referencia {
        private final int inicio;
        private final int fim;
        private final String nomeMovimento;

        Referencia(int inicio, int fim, String nomeMovimento) {
            this.inicio = inicio;
            this.fim = fim;
            this.nomeMovimento = nomeMovimento;
        }

        public int getInicio() { return inicio; }
        public int getFim() { return fim; }
        public String getNomeMovimento() { return nomeMovimento; }
    }

    private final String textoLimpo;
    private final List<Referencia> referencias;

    private TextoComReferencias(String textoLimpo, List<Referencia> referencias) {
        this.textoLimpo = textoLimpo;
        this.referencias = Collections.unmodifiableList(referencias);
    }

    public static TextoComReferencias interpretar(String texto) {
        StringBuilder limpo = new StringBuilder();
        List<Referencia> referencias = new ArrayList<>();
        Matcher matcher = REFERENCIA.matcher(texto);
        int cursor = 0;
        while (matcher.find()) {
            limpo.append(texto, cursor, matcher.start());
            int inicio = limpo.length();
            limpo.append(matcher.group(1));
            referencias.add(new Referencia(inicio, limpo.length(), matcher.group(1)));
            cursor = matcher.end();
        }
        limpo.append(texto.substring(cursor));
        return new TextoComReferencias(limpo.toString(), referencias);
    }

    public String getTextoLimpo() {
        return textoLimpo;
    }
    public List<Referencia> getReferencias() {
        return referencias;
    }
}
