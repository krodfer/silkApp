package com.example.ufabcirco.data;

public final class ConfiguracaoPlanilha {
    public static final String ID_DA_PLANILHA = "17g23jX5Su4rlUKW5Htq9pZRboW_5GxJieoYDlcTJe_w";
    public static final String INTERVALO = "Moves!A1:DZ";
    public static final String NOME_DO_APLICATIVO = "UFABCirco Android App";

    private final String chaveDeApi;
    private final String chaveDaContaDeServico;

    public ConfiguracaoPlanilha(String chaveDeApi, String chaveDaContaDeServico) {
        this.chaveDeApi = chaveDeApi;
        this.chaveDaContaDeServico = chaveDaContaDeServico;
    }

    public String getChaveDeApi() {
        return chaveDeApi;
    }
    public String getChaveDaContaDeServico() {
        return chaveDaContaDeServico;
    }
}
