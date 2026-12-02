package com.example.ufabcirco.ui.horarios;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.ufabcirco.R;

public class HorariosFragment extends Fragment {
    private static final String URL_DA_PAGINA = "https://ufabcirco.my.canva.site/oficinas/#page-1";
    private static final String DOMINIO_PERMITIDO = "ufabcirco.my.canva.site";

    private WebView paginaWeb;

    @SuppressLint("SetJavaScriptEnabled")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle estadoSalvo) {
        View raiz = inflater.inflate(R.layout.fragment_horarios, container, false);
        paginaWeb = raiz.findViewById(R.id.webviewHorarios);
        paginaWeb.getSettings().setJavaScriptEnabled(true);
        paginaWeb.getSettings().setDomStorageEnabled(true);
        paginaWeb.getSettings().setLoadsImagesAutomatically(true);
        paginaWeb.setWebChromeClient(new WebChromeClient());
        paginaWeb.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest requisicao) {
                return !DOMINIO_PERMITIDO.equals(requisicao.getUrl().getHost());
            }
        });
        paginaWeb.loadUrl(URL_DA_PAGINA);
        return raiz;
    }

    @Override
    public void onDestroyView() {
        if (paginaWeb != null) {
            ((ViewGroup) paginaWeb.getParent()).removeView(paginaWeb);
            paginaWeb.destroy();
            paginaWeb = null;
        }
        super.onDestroyView();
    }
}
