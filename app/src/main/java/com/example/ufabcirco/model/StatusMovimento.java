package com.example.ufabcirco.model;

public enum StatusMovimento {
    NAO_TENTOU(0, ""),
    JA_FEZ(1, "Já fez"),
    APRENDEU(2, "Aprendeu"),
    NAO_CONSEGUE(3, "Não consegue");

    private final int codigo;
    private final String rotulo;

    StatusMovimento(int codigo, String rotulo) {
        this.codigo = codigo;
        this.rotulo = rotulo;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getRotulo() {
        return rotulo;
    }

    public static StatusMovimento deCodigo(int codigo) {
        for (StatusMovimento status : values()) {
            if (status.codigo == codigo) {
                return status;
            }
        }
        return NAO_TENTOU;
    }

    public StatusMovimento proximo() {
        StatusMovimento[] todos = values();
        return todos[(ordinal() + 1) % todos.length];
    }

    public boolean isConquista() {
        return this == JA_FEZ || this == APRENDEU;
    }
    public boolean isRegistrado() {
        return this != NAO_TENTOU;
    }
}
