package com.example.ufabcirco.ui.comum;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.res.ResourcesCompat;

import com.example.ufabcirco.R;

public final class CircoDialogBuilder {
    private CircoDialogBuilder() {
    }

    public static AlertDialog.Builder criar(Context contexto, String titulo) {
        AlertDialog.Builder construtor = new AlertDialog.Builder(contexto, R.style.CustomAlertDialog);
        construtor.setCustomTitle(criarTitulo(contexto, titulo));
        return construtor;
    }

    private static TextView criarTitulo(Context contexto, String texto) {
        TextView titulo = new TextView(contexto);
        titulo.setText(texto);
        titulo.setPadding(0, Dimensoes.dp(contexto, 20), 0, Dimensoes.dp(contexto, 8));
        titulo.setGravity(Gravity.CENTER);
        titulo.setTextSize(24);
        titulo.setTextColor(Paleta.ROXO);
        Typeface pacifico = ResourcesCompat.getFont(contexto, R.font.pacifico);
        if (pacifico != null) {
            titulo.setTypeface(pacifico);
        } else {
            titulo.setTypeface(null, Typeface.BOLD);
        }
        return titulo;
    }

    public static void aplicarCores(AlertDialog dialogo) {
        if (dialogo.getWindow() != null) {
            dialogo.getWindow().setBackgroundDrawable(new ColorDrawable(Paleta.CREME));
        }
        if (dialogo.getButton(AlertDialog.BUTTON_POSITIVE) != null) {
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Paleta.ROXO);
        }
        if (dialogo.getButton(AlertDialog.BUTTON_NEGATIVE) != null) {
            dialogo.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Paleta.ROXO);
        }
    }

    public static void mostrar(AlertDialog.Builder construtor) {
        AlertDialog dialogo = construtor.create();
        dialogo.show();
        aplicarCores(dialogo);
    }
}
