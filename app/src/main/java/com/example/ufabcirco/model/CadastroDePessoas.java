package com.example.ufabcirco.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class CadastroDePessoas {
    private final List<Pessoa> pessoas = new ArrayList<>();

    public List<Pessoa> getTodas() {
        return Collections.unmodifiableList(new ArrayList<>(pessoas));
    }

    public void substituirTodas(List<Pessoa> novas) {
        pessoas.clear();
        for (Pessoa pessoa : novas) {
            if (!buscarPorId(pessoa.getId()).isPresent()) {
                pessoas.add(pessoa);
            }
        }
    }

    public Optional<Pessoa> buscarPorId(String id) {
        for (Pessoa pessoa : pessoas) {
            if (pessoa.getId().equals(id)) {
                return Optional.of(pessoa);
            }
        }
        return Optional.empty();
    }

    public boolean existeComNome(String nome) {
        return buscarPorId(Pessoa.gerarId(nome)).isPresent();
    }

    public List<Pessoa> buscarPorNomeParcial(String trecho) {
        List<Pessoa> encontradas = new ArrayList<>();
        if (trecho == null || trecho.trim().isEmpty()) {
            return encontradas;
        }
        List<String> palavrasBuscadas = separarPalavras(trecho);
        for (Pessoa pessoa : pessoas) {
            if (Collections.indexOfSubList(separarPalavras(pessoa.getNome()), palavrasBuscadas) != -1) {
                encontradas.add(pessoa);
            }
        }
        return encontradas;
    }

    private static List<String> separarPalavras(String texto) {
        return Arrays.asList(texto.trim().toLowerCase(Locale.ROOT).split("\\s+"));
    }

    public Pessoa cadastrar(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome vazio");
        }
        if (existeComNome(nome)) {
            throw new IllegalArgumentException("Pessoa já cadastrada: " + nome);
        }
        Pessoa nova = new Pessoa(nome);
        pessoas.add(0, nova);
        return nova;
    }

    public void moverParaTopo(String id) {
        for (int i = 1; i < pessoas.size(); i++) {
            if (pessoas.get(i).getId().equals(id)) {
                pessoas.add(0, pessoas.remove(i));
                return;
            }
        }
    }

    public Optional<Pessoa> atualizarStatus(String idPessoa, String nomeMovimento, StatusMovimento status) {
        for (int i = 0; i < pessoas.size(); i++) {
            if (pessoas.get(i).getId().equals(idPessoa)) {
                Pessoa atualizada = pessoas.get(i).comStatus(nomeMovimento, status);
                pessoas.set(i, atualizada);
                return Optional.of(atualizada);
            }
        }
        return Optional.empty();
    }
}
