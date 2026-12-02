package com.example.ufabcirco.ui.tabela;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;

import com.example.ufabcirco.R;
import com.example.ufabcirco.model.StatusMovimento;
import com.example.ufabcirco.ui.comum.Dimensoes;

import java.util.function.Consumer;

final class PopupDeStatus {
    private PopupDeStatus() {
    }

    static void mostrar(View celula, Consumer<StatusMovimento> aoEscolher) {
        Context contexto = celula.getContext();
        View conteudo = LayoutInflater.from(contexto).inflate(R.layout.custom_status_menu, null);
        PopupWindow popup = new PopupWindow(conteudo,
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        ligar(conteudo, R.id.btnWhite, StatusMovimento.NAO_TENTOU, popup, aoEscolher);
        ligar(conteudo, R.id.btnYellow, StatusMovimento.JA_FEZ, popup, aoEscolher);
        ligar(conteudo, R.id.btnBlue, StatusMovimento.APRENDEU, popup, aoEscolher);
        ligar(conteudo, R.id.btnRed, StatusMovimento.NAO_CONSEGUE, popup, aoEscolher);

        popup.setOutsideTouchable(true);
        popup.setFocusable(true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.showAsDropDown(celula, -Dimensoes.dp(contexto, 13), -celula.getHeight() - Dimensoes.dp(contexto, 2));
    }

    private static void ligar(View conteudo, int idDoBotao, StatusMovimento status, PopupWindow popup,
                              Consumer<StatusMovimento> aoEscolher) {
        conteudo.findViewById(idDoBotao).setOnClickListener(v -> {
            aoEscolher.accept(status);
            popup.dismiss();
        });
    }
}
