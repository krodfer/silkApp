package com.example.ufabcirco.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Movimento {
    public static final int NOTA_MINIMA = 0;
    public static final int NOTA_MAXIMA = 5;

    private final String nome;
    private final TipoMovimento tipo;
    private final List<Integer> notasDeDificuldade;
    private final List<String> fotos;
    private final List<String> videos;
    private final String texto;
    private final List<String> variantes;

    public Movimento(String nome, TipoMovimento tipo, List<Integer> notasDeDificuldade,
                     List<String> fotos, List<String> videos, String texto, List<String> variantes) {
        this.nome = nome.trim();
        this.tipo = tipo;
        this.notasDeDificuldade = copiaImutavel(notasDeDificuldade);
        this.fotos = copiaImutavel(fotos);
        this.videos = copiaImutavel(videos);
        this.texto = texto != null ? texto : "";
        this.variantes = copiaImutavel(variantes);
    }

    public static Movimento novo(String nome, TipoMovimento tipo, int notaInicial,
                                 String texto, List<String> variantes) {
        return new Movimento(nome, tipo, Collections.singletonList(notaInicial),
                null, null, texto, variantes);
    }

    private static <T> List<T> copiaImutavel(List<T> origem) {
        return origem == null
                ? Collections.<T>emptyList()
                : Collections.unmodifiableList(new ArrayList<>(origem));
    }

    public static boolean isNotaValida(int nota) {
        return nota >= NOTA_MINIMA && nota <= NOTA_MAXIMA;
    }

    public String getNome() { return nome; }
    public TipoMovimento getTipo() { return tipo; }
    public List<Integer> getNotasDeDificuldade() { return notasDeDificuldade; }
    public List<String> getFotos() { return fotos; }
    public List<String> getVideos() { return videos; }
    public String getTexto() { return texto; }
    public List<String> getVariantes() { return variantes; }

    public boolean isVideo(String url) {
        return videos.contains(url);
    }

    public double getMediaDificuldade() {
        if (notasDeDificuldade.isEmpty()) {
            return 0.0;
        }
        int soma = 0;
        for (int nota : notasDeDificuldade) {
            soma += nota;
        }
        return (double) soma / notasDeDificuldade.size();
    }

    public NivelDificuldade getNivelDificuldade() {
        return NivelDificuldade.deMedia(getMediaDificuldade());
    }

    public DescricaoMovimento getDescricao() {
        return DescricaoMovimento.deTexto(texto);
    }

    public Movimento comNota(int nota) {
        if (!isNotaValida(nota)) {
            throw new IllegalArgumentException("Nota fora do intervalo: " + nota);
        }
        List<Integer> novasNotas = new ArrayList<>(notasDeDificuldade);
        novasNotas.add(nota);
        return new Movimento(nome, tipo, novasNotas, fotos, videos, texto, variantes);
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (!(outro instanceof Movimento)) return false;
        Movimento movimento = (Movimento) outro;
        return tipo == movimento.tipo
                && nome.equals(movimento.nome)
                && notasDeDificuldade.equals(movimento.notasDeDificuldade)
                && fotos.equals(movimento.fotos)
                && videos.equals(movimento.videos)
                && texto.equals(movimento.texto)
                && variantes.equals(movimento.variantes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nome, tipo, notasDeDificuldade, fotos, videos, texto, variantes);
    }
}
