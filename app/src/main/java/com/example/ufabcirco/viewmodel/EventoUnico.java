package com.example.ufabcirco.viewmodel;

public final class EventoUnico<T> {
    private final T conteudo;
    private boolean consumido = false;

    public EventoUnico(T conteudo) {
        this.conteudo = conteudo;
    }

    public T consumir() {
        if (consumido) {
            return null;
        }
        consumido = true;
        return conteudo;
    }
}
