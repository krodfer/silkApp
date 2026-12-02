package com.example.ufabcirco.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.ufabcirco.model.Movimento;
import com.example.ufabcirco.model.Pessoa;

import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class SincronizadorPlanilhaTest {

    private static class RemotaFalsa implements PlanilhaRemota {
        int leituras = 0;
        final List<SnapshotPlanilha> escritas = new ArrayList<>();
        boolean falharAoEscrever = false;
        SnapshotPlanilha aEntregar = snapshot("remoto");
        Runnable aoLer = null;

        @Override
        public SnapshotPlanilha ler() {
            leituras++;
            if (aoLer != null) aoLer.run();
            return aEntregar;
        }

        @Override
        public void escrever(SnapshotPlanilha snapshot) throws IOException {
            if (falharAoEscrever) throw new IOException("sem rede");
            escritas.add(snapshot);
        }
    }

    private static final class OuvinteFalso implements SincronizadorPlanilha.Ouvinte {
        final List<SnapshotPlanilha> recebidos = new ArrayList<>();
        int falhasDeEnvio = 0;

        @Override
        public void aoReceberDadosRemotos(SnapshotPlanilha snapshot) {
            recebidos.add(snapshot);
        }

        @Override
        public void aoFalhar(boolean aoEscrever, Exception causa) {
            if (aoEscrever) falhasDeEnvio++;
        }
    }

    private final RemotaFalsa remota = new RemotaFalsa();
    private final OuvinteFalso ouvinte = new OuvinteFalso();
    private final AtomicLong agora = new AtomicLong(1_000_000);
    private boolean online = true;
    private final SincronizadorPlanilha sincronizador =
            new SincronizadorPlanilha(remota, () -> online, ouvinte, agora::get);

    private static SnapshotPlanilha snapshot(String nomePessoa) {
        return new SnapshotPlanilha(Collections.singletonList(new Pessoa(nomePessoa)),
                Collections.<Movimento>emptyList(), InfoPlanilha.vazia());
    }

    @Test
    public void semAlteracaoLocalLeDaPlanilha() {
        sincronizador.executarCiclo();

        assertEquals(1, remota.leituras);
        assertEquals(1, ouvinte.recebidos.size());
    }

    @Test
    public void offlineNaoFazNada() {
        online = false;
        sincronizador.executarCiclo();

        assertEquals(0, remota.leituras);
    }

    @Test
    public void alteracaoLocalSoEnviaDepoisDoDebounceENaoLeEnquantoIsso() {
        sincronizador.registrarAlteracaoLocal(snapshot("local"));

        sincronizador.executarCiclo();
        assertTrue(remota.escritas.isEmpty());
        assertEquals(0, remota.leituras);

        agora.addAndGet(SincronizadorPlanilha.DEBOUNCE_MS);
        sincronizador.executarCiclo();
        assertEquals(1, remota.escritas.size());
        assertEquals(snapshot("local"), remota.escritas.get(0));
    }

    @Test
    public void depoisDeEnviarEsperaAJanelaDeEdicaoAntesDeLer() {
        sincronizador.registrarAlteracaoLocal(snapshot("local"));
        agora.addAndGet(SincronizadorPlanilha.DEBOUNCE_MS);
        sincronizador.executarCiclo();

        agora.addAndGet(SincronizadorPlanilha.INTERVALO_MS);
        sincronizador.executarCiclo();
        assertEquals(0, remota.leituras);

        agora.addAndGet(SincronizadorPlanilha.JANELA_EDICAO_MS);
        sincronizador.executarCiclo();
        assertEquals(1, remota.leituras);
    }

    @Test
    public void falhaDeEnvioMantemPendenteENotificaUmaVezSoAteDarCerto() {
        remota.falharAoEscrever = true;
        sincronizador.registrarAlteracaoLocal(snapshot("local"));
        agora.addAndGet(SincronizadorPlanilha.DEBOUNCE_MS);

        sincronizador.executarCiclo();
        sincronizador.executarCiclo();
        assertEquals(1, ouvinte.falhasDeEnvio);

        remota.falharAoEscrever = false;
        sincronizador.executarCiclo();
        assertEquals(1, remota.escritas.size());
    }

    @Test
    public void leituraEmAndamentoEDescartadaSeUsuarioEditarNoMeioDela() {
        remota.aoLer = () -> sincronizador.registrarAlteracaoLocal(snapshot("editado durante a leitura"));

        sincronizador.executarCiclo();

        assertEquals(1, remota.leituras);
        assertTrue(ouvinte.recebidos.isEmpty());
    }

    @Test
    public void novaAlteracaoDuranteOEnvioNaoEPerdida() {
        SnapshotPlanilha primeira = snapshot("primeira");
        SnapshotPlanilha segunda = snapshot("segunda");
        RemotaFalsa remotaQueEditaNoMeio = new RemotaFalsa() {
            @Override
            public void escrever(SnapshotPlanilha snapshot) throws IOException {
                super.escrever(snapshot);
                if (snapshot.equals(primeira)) {
                    sincronizadorRef[0].registrarAlteracaoLocal(segunda);
                }
            }
        };
        SincronizadorPlanilha s = new SincronizadorPlanilha(remotaQueEditaNoMeio, () -> true, ouvinte, agora::get);
        sincronizadorRef[0] = s;

        s.registrarAlteracaoLocal(primeira);
        agora.addAndGet(SincronizadorPlanilha.DEBOUNCE_MS);
        s.executarCiclo();
        agora.addAndGet(SincronizadorPlanilha.DEBOUNCE_MS);
        s.executarCiclo();

        assertEquals(2, remotaQueEditaNoMeio.escritas.size());
        assertEquals(segunda, remotaQueEditaNoMeio.escritas.get(1));
    }

    private final SincronizadorPlanilha[] sincronizadorRef = new SincronizadorPlanilha[1];
}
