package com.example.ufabcirco.ui.tabela;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;

import com.example.ufabcirco.R;

import java.util.function.IntConsumer;

final class PopupDeNota {
    private static final int[] BOTOES_DAS_NOTAS = {
            R.id.btnStar0, R.id.btnStar1, R.id.btnStar2, R.id.btnStar3, R.id.btnStar4, R.id.btnStar5
    };

    private PopupDeNota() {
    }

    static void mostrar(View ancora, IntConsumer aoEscolher) {
        Context contexto = ancora.getContext();
        View conteudo = LayoutInflater.from(contexto).inflate(R.layout.star_rating_menu, null);
        PopupWindow popup = new PopupWindow(conteudo,
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        for (int nota = 0; nota < BOTOES_DAS_NOTAS.length; nota++) {
            final int notaEscolhida = nota;
            conteudo.findViewById(BOTOES_DAS_NOTAS[nota]).setOnClickListener(v -> {
                aoEscolher.accept(notaEscolhida);
                popup.dismiss();
            });
        }

        popup.setOutsideTouchable(true);
        popup.setFocusable(true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.showAsDropDown(ancora, 0, 0);
    }
}
