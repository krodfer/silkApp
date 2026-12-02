package com.example.ufabcirco.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class CatalogoDeMovimentos {
    private final List<Movimento> movimentos = new ArrayList<>();

    public List<Movimento> getTodos() {
        return Collections.unmodifiableList(new ArrayList<>(movimentos));
    }

    public void substituirTodos(List<Movimento> novos) {
        movimentos.clear();
        for (Movimento movimento : novos) {
            if (!buscarPorNome(movimento.getNome()).isPresent()) {
                movimentos.add(movimento);
            }
        }
    }

    public Optional<Movimento> buscarPorNome(String nome) {
        for (Movimento movimento : movimentos) {
            if (movimento.getNome().equalsIgnoreCase(nome.trim())) {
                return Optional.of(movimento);
            }
        }
        return Optional.empty();
    }

    public ResultadoOperacao adicionar(Movimento novo) {
        if (novo == null || novo.getNome().isEmpty()) {
            return ResultadoOperacao.INVALIDO;
        }
        if (buscarPorNome(novo.getNome()).isPresent()) {
            return ResultadoOperacao.DUPLICADO_NO_CADASTRO;
        }
        movimentos.add(novo);
        return ResultadoOperacao.SUCESSO;
    }

    public boolean adicionarNota(String nomeMovimento, int nota) {
        if (!Movimento.isNotaValida(nota)) {
            return false;
        }
        for (int i = 0; i < movimentos.size(); i++) {
            if (movimentos.get(i).getNome().equals(nomeMovimento)) {
                movimentos.set(i, movimentos.get(i).comNota(nota));
                return true;
            }
        }
        return false;
    }
}
