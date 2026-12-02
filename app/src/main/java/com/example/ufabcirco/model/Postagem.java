package com.example.ufabcirco.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Postagem {
    private final String url;
    private final List<String> tags;
    private final String nomeMovimento;

    public Postagem(String url, List<String> tags, String nomeMovimento) {
        this.url = url;
        this.tags = Collections.unmodifiableList(new ArrayList<>(tags));
        this.nomeMovimento = nomeMovimento;
    }

    public String getId() { return url; }
    public String getUrl() { return url; }
    public List<String> getTags() { return tags; }
    public String getNomeMovimento() { return nomeMovimento; }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (!(outro instanceof Postagem)) return false;
        Postagem postagem = (Postagem) outro;

        return url.equals(postagem.url) && Objects.equals(nomeMovimento, postagem.nomeMovimento);
    }

    @Override
    public int hashCode() {
        return Objects.hash(url, nomeMovimento);
    }
}
