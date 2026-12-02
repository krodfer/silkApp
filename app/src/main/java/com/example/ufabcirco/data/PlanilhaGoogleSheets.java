package com.example.ufabcirco.data;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.api.services.sheets.v4.model.ValueRange;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PlanilhaGoogleSheets implements PlanilhaRemota {
    private static final String URL_BASE = "https://sheets.googleapis.com/v4/spreadsheets/";
    private static final int TIMEOUT_MS = 15000;

    private final ConfiguracaoPlanilha configuracao;
    private final PlanilhaConversor conversor;
    private Sheets servicoDeEscrita;

    public PlanilhaGoogleSheets(ConfiguracaoPlanilha configuracao, PlanilhaConversor conversor) {
        this.configuracao = configuracao;
        this.conversor = conversor;
    }

    @Override
    public SnapshotPlanilha ler() throws IOException {
        HttpURLConnection conexao = null;
        try {
            URL url = new URL(URL_BASE + ConfiguracaoPlanilha.ID_DA_PLANILHA + "/values/"
                    + ConfiguracaoPlanilha.INTERVALO + "?key=" + configuracao.getChaveDeApi());
            conexao = (HttpURLConnection) url.openConnection();
            conexao.setConnectTimeout(TIMEOUT_MS);
            conexao.setReadTimeout(TIMEOUT_MS);

            int codigo = conexao.getResponseCode();

            if (codigo != HttpURLConnection.HTTP_OK) {
                InputStream erro = conexao.getErrorStream();

                String respostaErro = "";

                if (erro != null) {
                    respostaErro = new String(
                            erro.readAllBytes(),
                            StandardCharsets.UTF_8
                    );
                }

                throw new IOException(
                        "Leitura falhou (HTTP " + codigo + "): " + respostaErro
                );
            }

            return conversor.lerLinhas(extrairLinhas(lerCorpo(conexao)));
        } catch (JSONException e) {
            throw new IOException("Resposta inesperada da planilha", e);
        } finally {
            if (conexao != null) {
                conexao.disconnect();
            }
        }
    }

    private static String lerCorpo(HttpURLConnection conexao) throws IOException {
        StringBuilder corpo = new StringBuilder();
        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(conexao.getInputStream(), StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                corpo.append(linha);
            }
        }
        return corpo.toString();
    }

    private static List<List<String>> extrairLinhas(String json) throws JSONException {
        JSONArray valores = new JSONObject(json).getJSONArray("values");
        List<List<String>> linhas = new ArrayList<>();
        for (int i = 0; i < valores.length(); i++) {
            JSONArray celulas = valores.getJSONArray(i);
            List<String> linha = new ArrayList<>();
            for (int j = 0; j < celulas.length(); j++) {
                linha.add(celulas.optString(j, ""));
            }
            linhas.add(linha);
        }
        return linhas;
    }

    @Override
    public void escrever(SnapshotPlanilha snapshot) throws IOException {
        List<List<Object>> linhas = conversor.gerarLinhas(snapshot);
        if (linhas.isEmpty()) {
            return;
        }
        ValueRange corpo = new ValueRange().setValues(linhas);
        obterServicoDeEscrita().spreadsheets().values()
                .update(ConfiguracaoPlanilha.ID_DA_PLANILHA, ConfiguracaoPlanilha.INTERVALO, corpo)
                .setValueInputOption("RAW")
                .execute();
    }

    private Sheets obterServicoDeEscrita() throws IOException {
        if (servicoDeEscrita == null) {
            String chave = configuracao.getChaveDaContaDeServico();
            if (chave.isEmpty()) {
                throw new IOException("A chave da conta de serviço está vazia.");
            }
            GoogleCredential credencial = GoogleCredential
                    .fromStream(new ByteArrayInputStream(chave.getBytes(StandardCharsets.UTF_8)))
                    .createScoped(Collections.singleton(SheetsScopes.SPREADSHEETS));
            servicoDeEscrita = new Sheets.Builder(
                    new NetHttpTransport(), JacksonFactory.getDefaultInstance(), credencial)
                    .setApplicationName(ConfiguracaoPlanilha.NOME_DO_APLICATIVO)
                    .build();
        }
        return servicoDeEscrita;
    }
}
