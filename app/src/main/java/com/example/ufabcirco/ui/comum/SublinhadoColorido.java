package com.example.ufabcirco.ui.comum;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.style.ReplacementSpan;

public class SublinhadoColorido extends ReplacementSpan {
    private static final float AJUSTE_HORIZONTAL = -5f;
    private static final float AJUSTE_VERTICAL = 5f;

    private final int cor;
    private final float altura;

    public SublinhadoColorido(int cor, float altura) {
        this.cor = cor;
        this.altura = altura;
    }

    @Override
    public int getSize(Paint pincel, CharSequence texto, int inicio, int fim, Paint.FontMetricsInt metricas) {
        return Math.round(pincel.measureText(texto, inicio, fim));
    }

    @Override
    public void draw(Canvas canvas, CharSequence texto, int inicio, int fim,
                     float x, int topo, int linhaBase, int fundo, Paint pincel) {
        float largura = pincel.measureText(texto, inicio, fim);
        int corOriginal = pincel.getColor();
        pincel.setColor(cor);
        canvas.drawRect(new RectF(x, fundo - altura, x + largura, fundo), pincel);
        pincel.setColor(corOriginal);
        canvas.drawText(texto, inicio, fim, x + AJUSTE_HORIZONTAL, linhaBase + AJUSTE_VERTICAL, pincel);
    }
}
