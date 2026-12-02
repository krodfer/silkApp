package com.example.ufabcirco.data;

import com.example.ufabcirco.model.Movimento;
import com.example.ufabcirco.model.OrdenacaoMovimentos;
import com.example.ufabcirco.model.Pessoa;
import com.example.ufabcirco.model.StatusMovimento;
import com.example.ufabcirco.model.TipoMovimento;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class PlanilhaConversor {
    private static final int LINHA_NOMES = 0;
    private static final int LINHA_TIPOS = 1;
    private static final int LINHA_DIFICULDADES = 2;
    private static final int LINHA_FOTOS = 3;
    private static final int LINHA_VIDEOS = 4;
    private static final int LINHA_INFO = 5;
    private static final int LINHA_TEXTOS = 6;
    private static final int LINHA_VARIANTES = 7;
    private static final int PRIMEIRA_LINHA_DE_PESSOA = 8;

    private final String versaoDoApp;

    public PlanilhaConversor(String versaoDoApp) {
        this.versaoDoApp = versaoDoApp;
    }

    public SnapshotPlanilha lerLinhas(List<List<String>> linhas) {
        List<String> nomes = linha(linhas, LINHA_NOMES);
        List<Movimento> movimentos = lerMovimentos(linhas, nomes);
        List<Pessoa> pessoas = lerPessoas(linhas, nomes);
        InfoPlanilha info = InfoPlanilha.deCelulas(linha(linhas, LINHA_INFO));
        return new SnapshotPlanilha(pessoas, OrdenacaoMovimentos.DIFICULDADE.ordenar(movimentos), info);
    }

    private List<Movimento> lerMovimentos(List<List<String>> linhas, List<String> nomes) {
        Map<String, Movimento> porNome = new LinkedHashMap<>();
        for (int coluna = 1; coluna < nomes.size(); coluna++) {
            String nome = nomes.get(coluna).trim();
            if (nome.isEmpty()) {
                continue;
            }
            porNome.put(nome, new Movimento(
                    nome,
                    TipoMovimento.deCodigo(inteiro(celula(linhas, LINHA_TIPOS, coluna))),
                    ListaTextual.lerInteiros(celula(linhas, LINHA_DIFICULDADES, coluna)),
                    ListaTextual.lerTextos(celula(linhas, LINHA_FOTOS, coluna)),
                    ListaTextual.lerTextos(celula(linhas, LINHA_VIDEOS, coluna)),
                    celula(linhas, LINHA_TEXTOS, coluna),
                    ListaTextual.lerTextos(celula(linhas, LINHA_VARIANTES, coluna))));
        }
        return new ArrayList<>(porNome.values());
    }

    private List<Pessoa> lerPessoas(List<List<String>> linhas, List<String> nomesDosMovimentos) {
        Map<String, Pessoa> porId = new LinkedHashMap<>();
        for (int i = PRIMEIRA_LINHA_DE_PESSOA; i < linhas.size(); i++) {
            List<String> linha = linhas.get(i);
            if (linha.isEmpty() || linha.get(0).trim().isEmpty()) {
                continue;
            }
            Map<String, StatusMovimento> status = new HashMap<>();
            for (int coluna = 1; coluna < nomesDosMovimentos.size() && coluna < linha.size(); coluna++) {
                String nomeMovimento = nomesDosMovimentos.get(coluna).trim();
                if (!nomeMovimento.isEmpty()) {
                    status.put(nomeMovimento, StatusMovimento.deCodigo(inteiro(linha.get(coluna))));
                }
            }
            Pessoa pessoa = new Pessoa(linha.get(0), status);
            if (!porId.containsKey(pessoa.getId())) {
                porId.put(pessoa.getId(), pessoa);
            }
        }
        return new ArrayList<>(porId.values());
    }

    public List<List<Object>> gerarLinhas(SnapshotPlanilha snapshot) {
        List<List<Object>> linhas = new ArrayList<>();
        List<Movimento> movimentos = snapshot.getMovimentos();
        if (movimentos.isEmpty()) {
            return linhas;
        }

        List<Object> nomes = rotulo("Movimento");
        List<Object> tipos = rotulo("Tipo!");
        List<Object> dificuldades = rotulo("Dificuldade!");
        List<Object> fotos = rotulo("Foto!");
        List<Object> videos = rotulo("Video!");
        List<Object> textos = rotulo("Text!");
        List<Object> variantes = rotulo("Variantes!");
        for (Movimento movimento : movimentos) {
            nomes.add(movimento.getNome());
            tipos.add(movimento.getTipo().getCodigo());
            dificuldades.add(ListaTextual.formatar(movimento.getNotasDeDificuldade()));
            fotos.add(ListaTextual.formatar(movimento.getFotos()));
            videos.add(ListaTextual.formatar(movimento.getVideos()));
            textos.add(movimento.getTexto());
            variantes.add(ListaTextual.formatar(movimento.getVariantes()));
        }

        linhas.add(nomes);
        linhas.add(tipos);
        linhas.add(dificuldades);
        linhas.add(fotos);
        linhas.add(videos);
        linhas.add(snapshot.getInfo().paraLinha(versaoDoApp));
        linhas.add(textos);
        linhas.add(variantes);

        for (Pessoa pessoa : snapshot.getPessoas()) {
            List<Object> linha = new ArrayList<>();
            linha.add(pessoa.getNome());
            for (Movimento movimento : movimentos) {
                linha.add(pessoa.getStatus(movimento.getNome()).getCodigo());
            }
            linhas.add(linha);
        }
        return linhas;
    }

    private static List<Object> rotulo(String texto) {
        List<Object> linha = new ArrayList<>();
        linha.add(texto);
        return linha;
    }

    private static List<String> linha(List<List<String>> linhas, int indice) {
        return indice < linhas.size() ? linhas.get(indice) : new ArrayList<String>();
    }

    private static String celula(List<List<String>> linhas, int linha, int coluna) {
        List<String> celulas = linha(linhas, linha);
        return coluna < celulas.size() ? celulas.get(coluna) : "";
    }

    private static int inteiro(String texto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
