package com.example.ufabcirco.ui.comum;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;

import com.example.ufabcirco.R;

public class OutlineTextView extends AppCompatTextView {
    private int corDoContorno = Color.TRANSPARENT;
    private float larguraDoContorno = 0;
    private boolean desenhandoContorno = false;

    public OutlineTextView(@NonNull Context contexto) {
        super(contexto);
    }

    public OutlineTextView(@NonNull Context contexto, @Nullable AttributeSet atributos) {
        this(contexto, atributos, android.R.attr.textViewStyle);
    }

    public OutlineTextView(@NonNull Context contexto, @Nullable AttributeSet atributos, int estiloPadrao) {
        super(contexto, atributos, estiloPadrao);
        if (atributos != null) {
            TypedArray lidos = contexto.obtainStyledAttributes(atributos, R.styleable.OutlineTextView);
            try {
                corDoContorno = lidos.getColor(R.styleable.OutlineTextView_outlineColor, corDoContorno);
                larguraDoContorno = lidos.getDimension(R.styleable.OutlineTextView_outlineWidth, larguraDoContorno);
            } finally {
                lidos.recycle();
            }
        }
    }

    public void setOutlineColor(int cor) {
        this.corDoContorno = cor;
        invalidate();
    }

    public void setOutlineWidth(float largura) {
        this.larguraDoContorno = largura;
        invalidate();
    }

    @Override
    public void invalidate() {
        if (desenhandoContorno) {
            return;
        }
        super.invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (larguraDoContorno > 0) {
            Paint pincel = getPaint();
            int corDoTexto = getCurrentTextColor();
            Paint.Style estiloOriginal = pincel.getStyle();
            float larguraOriginal = pincel.getStrokeWidth();

            desenhandoContorno = true;
            pincel.setStyle(Paint.Style.STROKE);
            pincel.setStrokeWidth(larguraDoContorno);
            setTextColor(corDoContorno);
            super.onDraw(canvas);

            pincel.setStyle(estiloOriginal);
            pincel.setStrokeWidth(larguraOriginal);
            setTextColor(corDoTexto);
            desenhandoContorno = false;
        }
        super.onDraw(canvas);
    }

    @Override
    protected void onMeasure(int larguraSpec, int alturaSpec) {
        super.onMeasure(larguraSpec, alturaSpec);
        int largura = resolveSize(getMeasuredWidth() + (int) (larguraDoContorno * 2), larguraSpec);
        int altura = resolveSize(getMeasuredHeight() + (int) (larguraDoContorno * 2), alturaSpec);
        setMeasuredDimension(largura, altura);
    }
}
