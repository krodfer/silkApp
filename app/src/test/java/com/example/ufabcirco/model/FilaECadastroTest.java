package com.example.ufabcirco.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class FilaECadastroTest {

    @Test
    public void filaRecusaPessoaDuplicada() {
        FilaDePessoas fila = new FilaDePessoas();

        assertEquals(ResultadoOperacao.SUCESSO, fila.adicionar(new Pessoa("Ana")));
        assertEquals(ResultadoOperacao.DUPLICADO_NA_FILA, fila.adicionar(new Pessoa("ana")));
        assertEquals(ResultadoOperacao.INVALIDO, fila.adicionar(null));
        assertEquals(1, fila.getPessoas().size());
    }

    @Test
    public void reordenarSoRetornaVerdadeiroQuandoAOrdemMuda() {
        FilaDePessoas fila = new FilaDePessoas();
        Pessoa ana = new Pessoa("Ana");
        Pessoa bia = new Pessoa("Bia");
        fila.adicionar(ana);
        fila.adicionar(bia);

        assertFalse(fila.reordenar(Arrays.asList(ana, bia)));
        assertTrue(fila.reordenar(Arrays.asList(bia, ana)));
        assertEquals(bia, fila.getPessoas().get(0));
    }

    @Test
    public void atualizarVersaoSubstituiSoQuemEstaNaFila() {
        FilaDePessoas fila = new FilaDePessoas();
        fila.adicionar(new Pessoa("Ana"));
        Pessoa anaNova = new Pessoa("Ana").comStatus("Espacate", StatusMovimento.JA_FEZ);

        fila.atualizarVersoes(Arrays.asList(anaNova, new Pessoa("Bia")));

        assertEquals(1, fila.getPessoas().size());
        assertEquals(StatusMovimento.JA_FEZ, fila.getPessoas().get(0).getStatus("Espacate"));
    }

    @Test
    public void buscaParcialEncontraPalavrasEmSequenciaSemDiferenciarCaixa() {
        CadastroDePessoas cadastro = new CadastroDePessoas();
        cadastro.cadastrar("Maria Clara Souza");
        cadastro.cadastrar("Clara Nunes");
        cadastro.cadastrar("Joana");

        List<Pessoa> encontradas = cadastro.buscarPorNomeParcial("clara");
        assertEquals(2, encontradas.size());
        assertEquals(1, cadastro.buscarPorNomeParcial("MARIA CLARA").size());
        assertEquals(0, cadastro.buscarPorNomeParcial("Souza Maria").size());
        assertEquals(Collections.emptyList(), cadastro.buscarPorNomeParcial("   "));
    }

    @Test(expected = IllegalArgumentException.class)
    public void cadastrarNomeDuplicadoLancaExcecao() {
        CadastroDePessoas cadastro = new CadastroDePessoas();
        cadastro.cadastrar("Ana");
        cadastro.cadastrar("  ANA ");
    }

    @Test
    public void moverParaTopoReordenaOCadastro() {
        CadastroDePessoas cadastro = new CadastroDePessoas();
        cadastro.cadastrar("Ana");
        cadastro.cadastrar("Bia");
        cadastro.moverParaTopo(Pessoa.gerarId("Ana"));

        assertEquals("Ana", cadastro.getTodas().get(0).getNome());
    }

    @Test
    public void atualizarStatusRetornaPessoaNovaEMantemListaConsistente() {
        CadastroDePessoas cadastro = new CadastroDePessoas();
        cadastro.cadastrar("Ana");

        Pessoa atualizada = cadastro
                .atualizarStatus(Pessoa.gerarId("Ana"), "Espacate", StatusMovimento.APRENDEU).get();

        assertEquals(StatusMovimento.APRENDEU, atualizada.getStatus("Espacate"));
        assertEquals(atualizada, cadastro.getTodas().get(0));
        assertFalse(cadastro.atualizarStatus("inexistente", "X", StatusMovimento.JA_FEZ).isPresent());
    }
}
