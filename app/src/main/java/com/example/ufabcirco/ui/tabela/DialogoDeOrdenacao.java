package com.example.ufabcirco.ui.tabela;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.ufabcirco.R;
import com.example.ufabcirco.model.OrdenacaoMovimentos;
import com.example.ufabcirco.ui.comum.CircoDialogBuilder;
import com.example.ufabcirco.ui.comum.Dimensoes;
import com.example.ufabcirco.ui.comum.Paleta;

final class DialogoDeOrdenacao {

    interface Ouvinte {
        void aoEscolherOrdenacao(OrdenacaoMovimentos ordenacao);

        void aoBuscar(String trecho);
    }

    private static final int OPCAO_BUSCAR = OrdenacaoMovimentos.values().length;

    private DialogoDeOrdenacao() {
    }

    static void mostrar(Context contexto, OrdenacaoMovimentos atual, boolean buscaAtiva, Ouvinte ouvinte) {
        String[] opcoes = contexto.getResources().getStringArray(R.array.opcoes_ordenacao);
        String[] mensagens = contexto.getResources().getStringArray(R.array.mensagens_ordenacao);
        int itemMarcado = buscaAtiva ? OPCAO_BUSCAR : atual.ordinal();

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                contexto, android.R.layout.select_dialog_singlechoice, opcoes) {
            @NonNull
            @Override
            public View getView(int posicao, @Nullable View reaproveitada, @NonNull ViewGroup pai) {
                View item = super.getView(posicao, reaproveitada, pai);
                if (item instanceof TextView) {
                    ((TextView) item).setTextColor(Paleta.ROXO);
                }
                return item;
            }
        };

        AlertDialog.Builder construtor = CircoDialogBuilder.criar(contexto, contexto.getString(R.string.titulo_exibir_por));
        construtor.setSingleChoiceItems(adapter, itemMarcado, (dialogo, escolhido) -> {
            dialogo.dismiss();
            if (escolhido == OPCAO_BUSCAR) {
                mostrarBusca(contexto, ouvinte);
            } else {
                Toast.makeText(contexto, mensagens[escolhido], Toast.LENGTH_SHORT).show();
                ouvinte.aoEscolherOrdenacao(OrdenacaoMovimentos.values()[escolhido]);
            }
        });
        CircoDialogBuilder.mostrar(construtor);
    }

    private static void mostrarBusca(Context contexto, Ouvinte ouvinte) {
        EditText campo = new EditText(contexto);
        campo.setHint(R.string.dica_nome_do_movimento);
        campo.setTextColor(Paleta.ROXO);
        campo.setHintTextColor(Paleta.ROXO_DICA_DE_CAMPO);
        campo.setSingleLine(true);

        LinearLayout.LayoutParams parametros = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        parametros.setMargins(Dimensoes.dp(contexto, 22), Dimensoes.dp(contexto, 8),
                Dimensoes.dp(contexto, 22), Dimensoes.dp(contexto, 8));
        campo.setLayoutParams(parametros);

        LinearLayout conteudo = new LinearLayout(contexto);
        conteudo.setOrientation(LinearLayout.VERTICAL);
        conteudo.addView(campo);

        AlertDialog.Builder construtor = CircoDialogBuilder.criar(contexto, contexto.getString(R.string.titulo_buscar_movimento));
        construtor.setView(conteudo);
        construtor.setPositiveButton(R.string.procurar, (dialogo, botao) -> ouvinte.aoBuscar(campo.getText().toString()));
        construtor.setNegativeButton(R.string.cancelar, (dialogo, botao) -> dialogo.cancel());
        CircoDialogBuilder.mostrar(construtor);
    }
}
