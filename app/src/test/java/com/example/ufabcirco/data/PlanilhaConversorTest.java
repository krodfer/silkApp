package com.example.ufabcirco.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.ufabcirco.model.Movimento;
import com.example.ufabcirco.model.Pessoa;
import com.example.ufabcirco.model.StatusMovimento;
import com.example.ufabcirco.model.TipoMovimento;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class PlanilhaConversorTest {
    private final PlanilhaConversor conversor = new PlanilhaConversor("versao1.2");

    private static List<String> linha(String... celulas) {
        return new ArrayList<>(Arrays.asList(celulas));
    }

    private List<List<String>> planilhaDeExemplo() {
        List<List<String>> linhas = new ArrayList<>();
        linhas.add(linha("Movimento", "Espacate", "Queda Livre"));
        linhas.add(linha("Tipo!", "2", "4"));
        linhas.add(linha("Dificuldade!", "[1, 2, 3]", "[5]"));
        linhas.add(linha("Foto!", "[http://f/1.jpg]", "[]"));
        linhas.add(linha("Video!", "[]", "[http://v/1.mp4]"));
        linhas.add(linha("Info!", "instrutores[Ana, Bia]", "versao1.3"));
        linhas.add(linha("Text!", "$Dicas$ ok", ""));
        linhas.add(linha("Variantes!", "[Lateral]", "[]"));
        linhas.add(linha("Ana", "3", "1"));
        linhas.add(linha("Caio", "2"));
        linhas.add(linha(""));
        linhas.add(linha("ana", "1", "1"));
        return linhas;
    }

    @Test
    public void lerLinhasMontaMovimentosPessoasEInfo() {
        SnapshotPlanilha snapshot = conversor.lerLinhas(planilhaDeExemplo());

        assertEquals(2, snapshot.getMovimentos().size());
        assertEquals("Queda Livre", snapshot.getMovimentos().get(0).getNome());
        Movimento espacate = snapshot.getMovimentos().get(1);
        assertEquals(TipoMovimento.FIGURA, espacate.getTipo());
        assertEquals(Arrays.asList(1, 2, 3), espacate.getNotasDeDificuldade());
        assertEquals(Collections.singletonList("http://f/1.jpg"), espacate.getFotos());
        assertEquals(Collections.singletonList("Lateral"), espacate.getVariantes());

        assertEquals(2, snapshot.getPessoas().size());
        Pessoa ana = snapshot.getPessoas().get(0);
        assertEquals(StatusMovimento.NAO_CONSEGUE, ana.getStatus("Espacate"));
        assertEquals(StatusMovimento.JA_FEZ, ana.getStatus("Queda Livre"));
        assertEquals(StatusMovimento.APRENDEU, snapshot.getPessoas().get(1).getStatus("Espacate"));

        assertTrue(snapshot.getInfo().getInstrutores().contains("Bia"));
        assertEquals("1.3", snapshot.getInfo().getVersaoRemota());
    }

    @Test
    public void idsDasPessoasSaoEstaveisEntreLeituras() {
        Pessoa primeira = conversor.lerLinhas(planilhaDeExemplo()).getPessoas().get(0);
        Pessoa segunda = conversor.lerLinhas(planilhaDeExemplo()).getPessoas().get(0);

        assertEquals(primeira.getId(), segunda.getId());
        assertEquals(primeira, segunda);
    }

    @Test
    public void lerDuasVezesGeraSnapshotsIguais() {
        assertEquals(conversor.lerLinhas(planilhaDeExemplo()), conversor.lerLinhas(planilhaDeExemplo()));
    }

    @Test
    public void gerarELerDeNovoPreservaOsDados() {
        SnapshotPlanilha original = conversor.lerLinhas(planilhaDeExemplo());

        List<List<String>> comoTexto = new ArrayList<>();
        for (List<Object> linha : conversor.gerarLinhas(original)) {
            List<String> celulas = new ArrayList<>();
            for (Object celula : linha) {
                celulas.add(String.valueOf(celula));
            }
            comoTexto.add(celulas);
        }

        assertEquals(original, conversor.lerLinhas(comoTexto));
    }

    @Test
    public void semMovimentosNadaDeveSerGravado() {
        SnapshotPlanilha vazio = new SnapshotPlanilha(
                Collections.singletonList(new Pessoa("Ana")), Collections.<Movimento>emptyList(), InfoPlanilha.vazia());
        assertTrue(conversor.gerarLinhas(vazio).isEmpty());
    }

    @Test
    public void infoPadraoIncluiVersaoDoApp() {
        assertEquals(Arrays.<Object>asList("Info!", "instrutores[]", "versao1.2"),
                InfoPlanilha.vazia().paraLinha("versao1.2"));
    }

    @Test
    public void planilhaCurtaOuComCelulasInvalidasNaoQuebra() {
        List<List<String>> linhas = new ArrayList<>();
        linhas.add(linha("Movimento", "A", ""));
        linhas.add(linha("Tipo!", "x"));
        linhas.add(linha("Dificuldade!", "[1, lixo, 3]"));
        linhas.add(linha("Ana", "9"));

        SnapshotPlanilha snapshot = conversor.lerLinhas(linhas);

        assertEquals(1, snapshot.getMovimentos().size());
        assertEquals(TipoMovimento.SUBIDA, snapshot.getMovimentos().get(0).getTipo());
        assertEquals(Arrays.asList(1, 3), snapshot.getMovimentos().get(0).getNotasDeDificuldade());
        assertTrue(snapshot.getPessoas().isEmpty());
    }
}
