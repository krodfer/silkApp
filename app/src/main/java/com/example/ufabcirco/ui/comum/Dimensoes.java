package com.example.ufabcirco.ui.comum;

import android.content.Context;

public final class Dimensoes {
    private Dimensoes() {
    }

    public static int dp(Context contexto, int valorEmDp) {
        return Math.round(valorEmDp * contexto.getResources().getDisplayMetrics().density);
    }
}
