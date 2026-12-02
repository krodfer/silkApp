package com.example.ufabcirco.data;

import com.example.ufabcirco.model.FontePostagens;
import com.example.ufabcirco.model.Postagem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class PostagensFixas implements FontePostagens {
    private static final String URL_BASE = "https://drive.google.com/uc?export=download&id=";
    private static final List<String> TAGS = Arrays.asList("video", "porto", "chaveDeCintura");

    private static final String[][] VIDEOS = {
            {"1dqBpuYc1BFXQrLTRzrtu5ZGjPkU7Anfo", "Chave de Cintura & Giro"},
            {"1WQOQXr8GKkYKxEw3i56bv_cHoYVncrSo", "Escorpião rei & Espacate"},
            {"1aTg7Btom4daXQVAX1OkfSoFdOYu2B3d5", "Subida Crochê & Chave de Cintura"},
            {"1lFgABHtdGxEYQ61WIhAst3RMjX0mE1OV", "Espacate"},
            {"1FF1aTfXK0L-tQDCyunBz27q6h4IWiFX_", "Super homem"},
    };

    @Override
    public List<Postagem> obterTodas() {
        List<Postagem> postagens = new ArrayList<>();
        for (String[] video : VIDEOS) {
            postagens.add(new Postagem(URL_BASE + video[0], TAGS, video[1]));
        }
        return Collections.unmodifiableList(postagens);
    }
}
