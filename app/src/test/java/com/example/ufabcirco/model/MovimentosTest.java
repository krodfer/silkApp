package com.example.ufabcirco.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class MovimentosTest {

    private static Movimento movimento(String nome, TipoMovimento tipo, Integer... notas) {
        return new Movimento(nome, tipo, Arrays.asList(notas), null, null, "", null);
    }

    @Test
    public void mediaENivelDeDificuldade() {
        Movimento m = movimento("Espacate", TipoMovimento.FIGURA, 1, 2, 3);
        assertEquals(2.0, m.getMediaDificuldade(), 0.0001);
        assertEquals(NivelDificuldade.MEDIO, m.getNivelDificuldade());
        assertEquals(0.0, movimento("Vazio", TipoMovimento.GIRO).getMediaDificuldade(), 0.0);
    }

    @Test
    public void comNotaGeraNovoMovimentoESoAceitaNotasValidas() {
        Movimento original = movimento("Espacate", TipoMovimento.FIGURA, 2);
        Movimento novo = original.comNota(4);

        assertEquals(1, original.getNotasDeDificuldade().size());
        assertEquals(2, novo.getNotasDeDificuldade().size());
        assertFalse(Movimento.isNotaValida(6));
        assertFalse(Movimento.isNotaValida(-1));
        assertTrue(Movimento.isNotaValida(0));
    }

    @Test(expected = IllegalArgumentException.class)
    public void comNotaForaDoIntervaloLancaExcecao() {
        movimento("Espacate", TipoMovimento.FIGURA, 2).comNota(9);
    }

    @Test
    public void catalogoRecusaNomeDuplicadoEVazio() {
        CatalogoDeMovimentos catalogo = new CatalogoDeMovimentos();
        assertEquals(ResultadoOperacao.SUCESSO,
                catalogo.adicionar(movimento("Espacate", TipoMovimento.FIGURA, 1)));
        assertEquals(ResultadoOperacao.DUPLICADO_NO_CADASTRO,
                catalogo.adicionar(movimento("espacate", TipoMovimento.FIGURA, 1)));
        assertEquals(ResultadoOperacao.INVALIDO,
                catalogo.adicionar(movimento("   ", TipoMovimento.FIGURA, 1)));
    }

    @Test
    public void catalogoAdicionaNotaSoParaMovimentoExistenteENotaValida() {
        CatalogoDeMovimentos catalogo = new CatalogoDeMovimentos();
        catalogo.adicionar(movimento("Espacate", TipoMovimento.FIGURA, 1));

        assertTrue(catalogo.adicionarNota("Espacate", 5));
        assertFalse(catalogo.adicionarNota("Espacate", 7));
        assertFalse(catalogo.adicionarNota("Outro", 3));
        assertEquals(2, catalogo.getTodos().get(0).getNotasDeDificuldade().size());
    }

    @Test
    public void ordenacoesSeguemOsTresCriterios() {
        Movimento subidaFacil = movimento("Subida A", TipoMovimento.SUBIDA, 1);
        Movimento quedaMedia = movimento("Queda B", TipoMovimento.QUEDA, 3);
        Movimento quedaDificil = movimento("Queda A", TipoMovimento.QUEDA, 5);
        List<Movimento> todos = Arrays.asList(subidaFacil, quedaMedia, quedaDificil);

        assertEquals(Arrays.asList(quedaDificil, quedaMedia, subidaFacil),
                OrdenacaoMovimentos.DIFICULDADE.ordenar(todos));
        assertEquals(Arrays.asList(quedaDificil, quedaMedia, subidaFacil),
                OrdenacaoMovimentos.ALFABETICA_POR_BLOCOS.ordenar(todos));
        assertEquals(Arrays.asList(quedaDificil, quedaMedia, subidaFacil),
                OrdenacaoMovimentos.ALFABETICA_TOTAL.ordenar(todos));
        assertEquals(Collections.singletonList(subidaFacil),
                OrdenacaoMovimentos.filtrarPorNome(todos, " subida "));
    }

    @Test
    public void descricaoSeparaSecoesEIgnoraLinhasVazias() {
        DescricaoMovimento descricao = DescricaoMovimento.deTexto(
                "$Montagem$ passo 1\n\npasso 2\n$Dicas$ cuidado com o %Espacate%");

        assertEquals(2, descricao.getSecoes().size());
        assertEquals("Montagem", descricao.getSecoes().get(0).getTitulo());
        assertEquals(Arrays.asList("passo 1", "passo 2"), descricao.getSecoes().get(0).getLinhas());
        assertEquals("Dicas", descricao.getSecoes().get(1).getTitulo());
        assertTrue(DescricaoMovimento.deTexto("").isVazia());
        assertTrue(DescricaoMovimento.deTexto(null).isVazia());
    }

    @Test
    public void referenciasSaemDoTextoEFicamComPosicoesCorretas() {
        TextoComReferencias texto = TextoComReferencias.interpretar("Suba para %Espacate% e depois %Giro% ok");

        assertEquals("Suba para Espacate e depois Giro ok", texto.getTextoLimpo());
        assertEquals(2, texto.getReferencias().size());
        TextoComReferencias.Referencia primeira = texto.getReferencias().get(0);
        assertEquals("Espacate", texto.getTextoLimpo().substring(primeira.getInicio(), primeira.getFim()));
        TextoComReferencias.Referencia segunda = texto.getReferencias().get(1);
        assertEquals("Giro", texto.getTextoLimpo().substring(segunda.getInicio(), segunda.getFim()));
        assertEquals("Giro", segunda.getNomeMovimento());
    }
}
