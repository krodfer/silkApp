package com.example.ufabcirco.ui.comum;

import android.graphics.Color;

import java.util.Random;

public final class CorPastel {
    private static final float SATURACAO = 0.5f;
    private static final float BRILHO = 0.9f;
    private static final Random SORTEIO = new Random();

    private CorPastel() {
    }

    public static int aleatoria() {
        return Color.HSVToColor(new float[]{SORTEIO.nextFloat() * 360f, SATURACAO, BRILHO});
    }
}
