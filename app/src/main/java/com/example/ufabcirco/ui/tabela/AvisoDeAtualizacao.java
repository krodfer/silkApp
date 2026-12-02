package com.example.ufabcirco.ui.tabela;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import androidx.appcompat.app.AlertDialog;

import com.example.ufabcirco.R;

final class AvisoDeAtualizacao {
    private static final String URL_DE_DOWNLOAD = "https://github.com/krodfer/silkApp/releases";

    private AvisoDeAtualizacao() {
    }

    static void mostrar(Context contexto, String versaoInstalada) {
        new AlertDialog.Builder(contexto)
                .setTitle(R.string.titulo_atualizacao_disponivel)
                .setMessage(contexto.getString(R.string.mensagem_atualizacao_disponivel, versaoInstalada))
                .setPositiveButton(R.string.baixar_agora, (dialogo, botao) ->
                        contexto.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(URL_DE_DOWNLOAD))))
                .setNegativeButton(R.string.depois, null)
                .setCancelable(false)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }
}
