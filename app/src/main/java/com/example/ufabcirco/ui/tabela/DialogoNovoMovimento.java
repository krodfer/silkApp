package com.example.ufabcirco.ui.tabela;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.ufabcirco.R;
import com.example.ufabcirco.model.ResultadoOperacao;
import com.example.ufabcirco.model.TipoMovimento;
import com.example.ufabcirco.ui.comum.CircoDialogBuilder;
import com.example.ufabcirco.viewmodel.CircoViewModel;

import java.util.ArrayList;
import java.util.List;

final class DialogoNovoMovimento {
    private DialogoNovoMovimento() {
    }

    static void mostrar(Context contexto, LayoutInflater inflater, CircoViewModel viewModel) {
        View formulario = inflater.inflate(R.layout.dialog_add_movimento, null);
        EditText campoNome = formulario.findViewById(R.id.editNomeMovimento);
        Spinner campoTipo = formulario.findViewById(R.id.spinnerTipo);
        RatingBar campoDificuldade = formulario.findViewById(R.id.ratingDificuldade);
        EditText campoDescricao = formulario.findViewById(R.id.editDescricao);
        EditText campoVariantes = formulario.findViewById(R.id.editVariantes);

        ArrayAdapter<String> adapterDosTipos = new ArrayAdapter<>(contexto, R.layout.spinner_add_move, rotulosDosTipos());
        adapterDosTipos.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        campoTipo.setAdapter(adapterDosTipos);

        AlertDialog.Builder construtor = CircoDialogBuilder.criar(contexto, contexto.getString(R.string.titulo_novo_movimento));
        construtor.setView(formulario);
        construtor.setPositiveButton(R.string.adicionar, null);
        construtor.setNegativeButton(R.string.cancelar, null);

        AlertDialog dialogo = construtor.create();
        dialogo.show();
        CircoDialogBuilder.aplicarCores(dialogo);

        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(botao -> {
            ResultadoOperacao resultado = viewModel.adicionarMovimento(
                    campoNome.getText().toString(),
                    TipoMovimento.values()[campoTipo.getSelectedItemPosition()],
                    (int) campoDificuldade.getRating(),
                    campoDescricao.getText().toString(),
                    separarVariantes(campoVariantes.getText().toString()));

            if (resultado == ResultadoOperacao.SUCESSO) {
                Toast.makeText(contexto, R.string.movimento_adicionado, Toast.LENGTH_SHORT).show();
                dialogo.dismiss();
            } else {
                int erro = resultado == ResultadoOperacao.DUPLICADO_NO_CADASTRO
                        ? R.string.movimento_ja_existe : R.string.movimento_sem_nome;
                Toast.makeText(contexto, erro, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private static String[] rotulosDosTipos() {
        TipoMovimento[] tipos = TipoMovimento.values();
        String[] rotulos = new String[tipos.length];
        for (int i = 0; i < tipos.length; i++) {
            rotulos[i] = tipos[i].getRotulo();
        }
        return rotulos;
    }

    private static List<String> separarVariantes(String texto) {
        List<String> variantes = new ArrayList<>();
        for (String parte : texto.split(",")) {
            if (!parte.trim().isEmpty()) {
                variantes.add(parte.trim());
            }
        }
        return variantes;
    }
}
