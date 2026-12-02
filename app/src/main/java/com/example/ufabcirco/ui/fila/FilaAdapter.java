package com.example.ufabcirco.ui.fila;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ufabcirco.R;
import com.example.ufabcirco.model.Pessoa;
import com.example.ufabcirco.model.StatusMovimento;
import com.example.ufabcirco.ui.comum.Dimensoes;
import com.example.ufabcirco.ui.comum.Paleta;
import com.example.ufabcirco.ui.comum.PosicaoCircular;
import com.google.android.flexbox.FlexboxLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class FilaAdapter extends RecyclerView.Adapter<FilaAdapter.PessoaViewHolder> {
    public interface Acoes {
        void aoTocar(Pessoa pessoa);

        void aoRemover(Pessoa pessoa);
    }

    private final List<Pessoa> pessoas = new ArrayList<>();
    private final Acoes acoes;
    private String idSelecionado = null;
    private int corDaSelecao = Color.TRANSPARENT;

    public FilaAdapter(Acoes acoes) {
        this.acoes = acoes;
    }

    public List<Pessoa> getPessoas() {
        return new ArrayList<>(pessoas);
    }

    public boolean isVazio() {
        return pessoas.isEmpty();
    }

    public String getIdSelecionado() {
        return idSelecionado;
    }

    public Pessoa getPessoaNaPosicao(int posicaoVirtual) {
        if (pessoas.isEmpty() || posicaoVirtual < 0) {
            return null;
        }
        return pessoas.get(PosicaoCircular.indiceReal(posicaoVirtual, pessoas.size()));
    }

    public void setPessoas(List<Pessoa> novas) {
        if (pessoas.equals(novas)) {
            return;
        }
        pessoas.clear();
        pessoas.addAll(novas);
        notifyDataSetChanged();
    }

    public void setSelecao(String idSelecionado, int cor) {
        this.idSelecionado = idSelecionado;
        this.corDaSelecao = cor;
        notifyDataSetChanged();
    }

    public void trocar(int posicaoOrigem, int posicaoDestino) {
        if (pessoas.isEmpty()) {
            return;
        }
        Collections.swap(pessoas,
                PosicaoCircular.indiceReal(posicaoOrigem, pessoas.size()),
                PosicaoCircular.indiceReal(posicaoDestino, pessoas.size()));
        notifyItemMoved(posicaoOrigem, posicaoDestino);
    }

    @NonNull
    @Override
    public PessoaViewHolder onCreateViewHolder(@NonNull ViewGroup pai, int tipo) {
        View item = LayoutInflater.from(pai.getContext()).inflate(R.layout.item_pessoa, pai, false);
        return new PessoaViewHolder(item);
    }

    @Override
    public void onBindViewHolder(@NonNull PessoaViewHolder holder, int posicao) {
        Pessoa pessoa = getPessoaNaPosicao(posicao);
        if (pessoa != null) {
            holder.vincular(pessoa, pessoa.getId().equals(idSelecionado), corDaSelecao, acoes);
        }
    }

    @Override
    public int getItemCount() {
        return PosicaoCircular.contagemVirtual(pessoas.size());
    }

    static class PessoaViewHolder extends RecyclerView.ViewHolder {
        private final TextView textoNome;
        private final FlexboxLayout chips;
        private final Button botaoRemover;
        private final Context contexto;

        PessoaViewHolder(@NonNull View itemView) {
            super(itemView);
            contexto = itemView.getContext();
            textoNome = itemView.findViewById(R.id.textViewNome);
            chips = itemView.findViewById(R.id.flexboxMoves);
            botaoRemover = itemView.findViewById(R.id.buttonRemover);
        }

        void vincular(Pessoa pessoa, boolean selecionada, int corDaSelecao, Acoes acoes) {
            textoNome.setText(pessoa.getNome());
            aplicarFundo(selecionada, corDaSelecao);
            preencherChips(pessoa);
            botaoRemover.setOnClickListener(v -> acoes.aoRemover(pessoa));
            itemView.setOnClickListener(v -> acoes.aoTocar(pessoa));
        }

        private void aplicarFundo(boolean selecionada, int cor) {
            if (!selecionada) {
                itemView.setBackgroundColor(Color.TRANSPARENT);
                return;
            }
            GradientDrawable fundo = new GradientDrawable();
            fundo.setShape(GradientDrawable.RECTANGLE);
            fundo.setCornerRadius(Dimensoes.dp(contexto, 8));
            fundo.setColor(cor);
            itemView.setBackground(fundo);
        }

        private void preencherChips(Pessoa pessoa) {
            chips.removeAllViews();

            for (Map.Entry<String, StatusMovimento> entrada : new TreeMap<>(pessoa.getStatusRegistrados()).entrySet()) {
                if (entrada.getValue().isConquista()) {
                    chips.addView(criarChip(entrada.getKey(), entrada.getValue()));
                }
            }
        }

        private TextView criarChip(String nomeDoMovimento, StatusMovimento status) {
            TextView chip = new TextView(contexto);
            chip.setText(nomeDoMovimento);
            chip.setTextColor(Paleta.PRETO);
            chip.setPadding(Dimensoes.dp(contexto, 6), Dimensoes.dp(contexto, 3),
                    Dimensoes.dp(contexto, 6), Dimensoes.dp(contexto, 3));

            GradientDrawable fundo = new GradientDrawable();
            fundo.setShape(GradientDrawable.RECTANGLE);
            fundo.setCornerRadius(Dimensoes.dp(contexto, 11));
            fundo.setStroke(Math.max(1, Dimensoes.dp(contexto, 1)), Paleta.PRETO);
            fundo.setColor(Paleta.corDoChipNaFila(status));
            chip.setBackground(fundo);

            FlexboxLayout.LayoutParams parametros = new FlexboxLayout.LayoutParams(
                    FlexboxLayout.LayoutParams.WRAP_CONTENT, FlexboxLayout.LayoutParams.WRAP_CONTENT);
            int margem = Dimensoes.dp(contexto, 3);
            parametros.setMargins(margem, margem, margem, margem);
            chip.setLayoutParams(parametros);
            return chip;
        }
    }
}
