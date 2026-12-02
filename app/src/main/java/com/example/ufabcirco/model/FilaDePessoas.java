package com.example.ufabcirco.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class FilaDePessoas {
    private final List<Pessoa> pessoas = new ArrayList<>();

    public List<Pessoa> getPessoas() {
        return Collections.unmodifiableList(new ArrayList<>(pessoas));
    }

    public boolean contem(String idPessoa) {
        return indiceDe(idPessoa) >= 0;
    }

    public ResultadoOperacao adicionar(Pessoa pessoa) {
        if (pessoa == null) {
            return ResultadoOperacao.INVALIDO;
        }
        if (contem(pessoa.getId())) {
            return ResultadoOperacao.DUPLICADO_NA_FILA;
        }
        pessoas.add(pessoa);
        return ResultadoOperacao.SUCESSO;
    }

    public boolean remover(String idPessoa) {
        int indice = indiceDe(idPessoa);
        if (indice < 0) {
            return false;
        }
        pessoas.remove(indice);
        return true;
    }

    public boolean reordenar(List<Pessoa> novaOrdem) {
        if (novaOrdem == null || novaOrdem.equals(pessoas)) {
            return false;
        }
        pessoas.clear();
        pessoas.addAll(novaOrdem);
        return true;
    }

    public void atualizarVersoes(List<Pessoa> versoesAtuais) {
        for (Pessoa atual : versoesAtuais) {
            atualizarVersao(atual);
        }
    }

    public void atualizarVersao(Pessoa atual) {
        int indice = indiceDe(atual.getId());
        if (indice >= 0) {
            pessoas.set(indice, atual);
        }
    }

    private int indiceDe(String idPessoa) {
        for (int i = 0; i < pessoas.size(); i++) {
            if (pessoas.get(i).getId().equals(idPessoa)) {
                return i;
            }
        }
        return -1;
    }
}
