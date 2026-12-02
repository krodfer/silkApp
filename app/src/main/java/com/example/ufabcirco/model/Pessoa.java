package com.example.ufabcirco.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public final class Pessoa {
    private final String id;
    private final String nome;
    private final Map<String, StatusMovimento> statusPorMovimento;

    public Pessoa(String nome) {
        this(nome, Collections.<String, StatusMovimento>emptyMap());
    }

    public Pessoa(String nome, Map<String, StatusMovimento> statusPorMovimento) {
        this.nome = nome.trim();
        this.id = gerarId(nome);
        Map<String, StatusMovimento> copia = new HashMap<>();
        for (Map.Entry<String, StatusMovimento> entrada : statusPorMovimento.entrySet()) {
            if (entrada.getValue() != StatusMovimento.NAO_TENTOU) {
                copia.put(entrada.getKey(), entrada.getValue());
            }
        }
        this.statusPorMovimento = Collections.unmodifiableMap(copia);
    }

    public static String gerarId(String nome) {
        return nome.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public StatusMovimento getStatus(String nomeMovimento) {
        StatusMovimento status = statusPorMovimento.get(nomeMovimento);
        return status != null ? status : StatusMovimento.NAO_TENTOU;
    }

    public Map<String, StatusMovimento> getStatusRegistrados() {
        return statusPorMovimento;
    }

    public Pessoa comStatus(String nomeMovimento, StatusMovimento novoStatus) {
        Map<String, StatusMovimento> novoMapa = new HashMap<>(statusPorMovimento);
        novoMapa.put(nomeMovimento, novoStatus);
        return new Pessoa(nome, novoMapa);
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (!(outro instanceof Pessoa)) return false;
        Pessoa pessoa = (Pessoa) outro;
        return id.equals(pessoa.id)
                && nome.equals(pessoa.nome)
                && statusPorMovimento.equals(pessoa.statusPorMovimento);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nome, statusPorMovimento);
    }
}
