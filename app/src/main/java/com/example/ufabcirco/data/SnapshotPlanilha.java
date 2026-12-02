package com.example.ufabcirco.data;

import com.example.ufabcirco.model.Movimento;
import com.example.ufabcirco.model.Pessoa;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class SnapshotPlanilha {
    private final List<Pessoa> pessoas;
    private final List<Movimento> movimentos;
    private final InfoPlanilha info;

    public SnapshotPlanilha(List<Pessoa> pessoas, List<Movimento> movimentos, InfoPlanilha info) {
        this.pessoas = Collections.unmodifiableList(new ArrayList<>(pessoas));
        this.movimentos = Collections.unmodifiableList(new ArrayList<>(movimentos));
        this.info = info;
    }

    public List<Pessoa> getPessoas() { return pessoas; }
    public List<Movimento> getMovimentos() { return movimentos; }
    public InfoPlanilha getInfo() { return info; }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (!(outro instanceof SnapshotPlanilha)) return false;
        SnapshotPlanilha snapshot = (SnapshotPlanilha) outro;
        return pessoas.equals(snapshot.pessoas)
                && movimentos.equals(snapshot.movimentos)
                && info.equals(snapshot.info);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pessoas, movimentos, info);
    }
}
