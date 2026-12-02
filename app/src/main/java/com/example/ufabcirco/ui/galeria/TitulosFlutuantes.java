package com.example.ufabcirco.ui.galeria;

import android.view.View;
import android.widget.VideoView;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ufabcirco.R;
import com.example.ufabcirco.model.Postagem;
import com.example.ufabcirco.ui.comum.CorPastel;
import com.example.ufabcirco.ui.comum.Dimensoes;
import com.example.ufabcirco.ui.comum.OutlineTextView;

import java.util.HashMap;
import java.util.Map;

final class TitulosFlutuantes {
    private static final int DESLOCAMENTO_X_DP = 25;
    private static final int DESLOCAMENTO_Y_DP = -60;
    private static final float LARGURA_DO_CONTORNO = 10f;

    private final OutlineTextView acima;
    private final OutlineTextView centro;
    private final OutlineTextView abaixo;
    private final Map<String, Integer> corPorPostagem = new HashMap<>();

    TitulosFlutuantes(OutlineTextView acima, OutlineTextView centro, OutlineTextView abaixo) {
        this.acima = acima;
        this.centro = centro;
        this.abaixo = abaixo;
    }

    void atualizar(LinearLayoutManager layout, GaleriaAdapter adapter, int posicaoCentral) {
        if (posicaoCentral == -1) {
            esconder(acima);
            esconder(centro);
            esconder(abaixo);
            return;
        }
        posicionar(layout, adapter, posicaoCentral, centro);
        posicionar(layout, adapter, posicaoCentral - 1, acima);
        posicionar(layout, adapter, posicaoCentral + 1, abaixo);
    }

    private void posicionar(LinearLayoutManager layout, GaleriaAdapter adapter, int posicao, OutlineTextView titulo) {
        View item = layout.findViewByPosition(posicao);
        Postagem postagem = adapter.getPostagemNaPosicao(posicao);
        VideoView video = item != null ? item.findViewById(R.id.videoViewPost) : null;
        if (postagem == null || video == null) {
            esconder(titulo);
            return;
        }

        int[] local = new int[2];
        video.getLocationOnScreen(local);
        titulo.setX(local[0] + Dimensoes.dp(titulo.getContext(), DESLOCAMENTO_X_DP));
        titulo.setY(local[1] + Dimensoes.dp(titulo.getContext(), DESLOCAMENTO_Y_DP));
        titulo.setOutlineWidth(LARGURA_DO_CONTORNO);
        titulo.setText(postagem.getNomeMovimento());
        titulo.setTextColor(corDa(postagem));
        titulo.setVisibility(View.VISIBLE);
    }

    private int corDa(Postagem postagem) {
        Integer cor = corPorPostagem.get(postagem.getId());
        if (cor == null) {
            cor = CorPastel.aleatoria();
            corPorPostagem.put(postagem.getId(), cor);
        }
        return cor;
    }

    private static void esconder(View titulo) {
        titulo.setVisibility(View.INVISIBLE);
    }
}
