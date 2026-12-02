package com.example.ufabcirco.data;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

public final class ConectividadeAndroid implements ConectividadeRede {
    private final ConnectivityManager gerenciador;

    public ConectividadeAndroid(Context contexto) {
        this.gerenciador = (ConnectivityManager) contexto.getApplicationContext()
                .getSystemService(Context.CONNECTIVITY_SERVICE);
    }

    @Override
    public boolean isOnline() {
        if (gerenciador == null) {
            return false;
        }
        Network rede = gerenciador.getActiveNetwork();
        NetworkCapabilities capacidades = rede != null ? gerenciador.getNetworkCapabilities(rede) : null;
        return capacidades != null
                && capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}
