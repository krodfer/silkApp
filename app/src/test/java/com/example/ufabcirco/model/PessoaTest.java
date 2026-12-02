package com.example.ufabcirco.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

public class PessoaTest {

    @Test
    public void idContinuaIgualParaMesmoNomeIndependenteDeCaixaEEspacos() {
        assertEquals(new Pessoa("Ana  Souza").getId(), new Pessoa("  ana souza ").getId());
    }

    @Test
    public void comStatusNaoAlteraOObjetoOriginal() {
        Pessoa original = new Pessoa("Ana");
        Pessoa atualizada = original.comStatus("Espacate", StatusMovimento.APRENDEU);

        assertEquals(StatusMovimento.NAO_TENTOU, original.getStatus("Espacate"));
        assertEquals(StatusMovimento.APRENDEU, atualizada.getStatus("Espacate"));
        assertNotEquals(original, atualizada);
    }

    @Test
    public void statusNaoTentouExplicitoEquivaleAAusenciaDeStatus() {
        Pessoa semStatus = new Pessoa("Ana");
        Pessoa comZero = semStatus.comStatus("Espacate", StatusMovimento.NAO_TENTOU);

        assertEquals(semStatus, comZero);
        assertEquals(semStatus.hashCode(), comZero.hashCode());
    }

    @Test
    public void statusCicloPassaPorTodosEVoltaAoInicio() {
        StatusMovimento status = StatusMovimento.NAO_TENTOU.proximo();
        assertEquals(StatusMovimento.JA_FEZ, status);
        status = status.proximo().proximo();
        assertEquals(StatusMovimento.NAO_CONSEGUE, status);
        assertEquals(StatusMovimento.NAO_TENTOU, status.proximo());
    }

    @Test
    public void codigoDesconhecidoViraNaoTentou() {
        assertEquals(StatusMovimento.NAO_TENTOU, StatusMovimento.deCodigo(99));
    }
}
