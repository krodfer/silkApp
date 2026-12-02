package com.example.ufabcirco.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class GaleriaDePostagens {
    private final FontePostagens fonte;

    public GaleriaDePostagens(FontePostagens fonte) {
        this.fonte = fonte;
    }

    public List<Postagem> embaralhadas() {
        List<Postagem> postagens = new ArrayList<>(fonte.obterTodas());
        Collections.shuffle(postagens);
        return postagens;
    }
}
