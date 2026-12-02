package com.example.ufabcirco.model;

public enum TipoMovimento {
    SUBIDA(0, "Subida"),
    TRAVA(1, "Trava"),
    FIGURA(2, "Figura"),
    GIRO(3, "Giro"),
    QUEDA(4, "Queda");

    private final int codigo;
    private final String rotulo;

    TipoMovimento(int codigo, String rotulo) {
        this.codigo = codigo;
        this.rotulo = rotulo;
    }

    public int getCodigo() {
        return codigo;
    }
    public String getRotulo() {
        return rotulo;
    }

    public static TipoMovimento deCodigo(int codigo) {
        for (TipoMovimento tipo : values()) {
            if (tipo.codigo == codigo) {
                return tipo;
            }
        }
        return SUBIDA;
    }
}
