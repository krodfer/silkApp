package com.example.ufabcirco.ui.fila;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ufabcirco.model.Pessoa;

import java.util.List;

final class ArrastarParaReordenarCallback extends ItemTouchHelper.SimpleCallback {

    interface Ouvinte {
        void aoSoltarComNovaOrdem(List<Pessoa> novaOrdem);

        void aoDeslizarParaRemover(Pessoa pessoa);
    }

    private final FilaAdapter adapter;
    private final Ouvinte ouvinte;

    ArrastarParaReordenarCallback(FilaAdapter adapter, Ouvinte ouvinte) {
        super(ItemTouchHelper.UP | ItemTouchHelper.DOWN, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT);
        this.adapter = adapter;
        this.ouvinte = ouvinte;
    }

    @Override
    public int getMovementFlags(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
        Pessoa pessoa = adapter.getPessoaNaPosicao(viewHolder.getAdapterPosition());
        boolean estaSelecionada = pessoa != null && pessoa.getId().equals(adapter.getIdSelecionado());
        return estaSelecionada
                ? makeMovementFlags(ItemTouchHelper.UP | ItemTouchHelper.DOWN,
                        ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT)
                : makeMovementFlags(0, 0);
    }

    @Override
    public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder origem,
                          @NonNull RecyclerView.ViewHolder destino) {
        adapter.trocar(origem.getAdapterPosition(), destino.getAdapterPosition());
        return true;
    }

    @Override
    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direcao) {
        Pessoa pessoa = adapter.getPessoaNaPosicao(viewHolder.getAdapterPosition());
        if (pessoa != null) {
            ouvinte.aoDeslizarParaRemover(pessoa);
        }
    }

    @Override
    public void clearView(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
        super.clearView(recyclerView, viewHolder);
        ouvinte.aoSoltarComNovaOrdem(adapter.getPessoas());
    }
}
