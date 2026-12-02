package com.example.ufabcirco.data;

import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.LongSupplier;

public final class SincronizadorPlanilha {
    public static final long INTERVALO_MS = 3000;
    public static final long DEBOUNCE_MS = 1000;
    public static final long JANELA_EDICAO_MS = 10000;

    public interface Ouvinte {
        void aoReceberDadosRemotos(SnapshotPlanilha snapshot);

        void aoFalhar(boolean aoEscrever, Exception causa);
    }

    private final PlanilhaRemota remota;
    private final ConectividadeRede rede;
    private final Ouvinte ouvinte;
    private final LongSupplier relogio;

    private final AtomicReference<SnapshotPlanilha> envioPendente = new AtomicReference<>();
    private volatile long ultimaAlteracaoLocal = 0;
    private boolean falhaDeEnvioNotificada = false;
    private ScheduledExecutorService executor;

    public SincronizadorPlanilha(PlanilhaRemota remota, ConectividadeRede rede, Ouvinte ouvinte) {
        this(remota, rede, ouvinte, System::currentTimeMillis);
    }

    SincronizadorPlanilha(PlanilhaRemota remota, ConectividadeRede rede, Ouvinte ouvinte, LongSupplier relogio) {
        this.remota = remota;
        this.rede = rede;
        this.ouvinte = ouvinte;
        this.relogio = relogio;
    }

    public synchronized void iniciar() {
        if (executor != null) {
            return;
        }
        executor = Executors.newSingleThreadScheduledExecutor();
        executor.scheduleWithFixedDelay(this::executarCicloSeguro, 0, INTERVALO_MS, TimeUnit.MILLISECONDS);
    }

    public synchronized void parar() {
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
    }

    public void registrarAlteracaoLocal(SnapshotPlanilha estadoAtual) {
        envioPendente.set(estadoAtual);
        ultimaAlteracaoLocal = relogio.getAsLong();
    }

    private void executarCicloSeguro() {
        try {
            executarCiclo();
        } catch (RuntimeException inesperada) {
            ouvinte.aoFalhar(false, inesperada);
        }
    }

    void executarCiclo() {
        if (!rede.isOnline()) {
            return;
        }
        SnapshotPlanilha pendente = envioPendente.get();
        if (pendente != null) {
            enviarSePassouDebounce(pendente);
        } else {
            lerSeUsuarioNaoEstaEditando();
        }
    }

    private void enviarSePassouDebounce(SnapshotPlanilha pendente) {
        if (relogio.getAsLong() - ultimaAlteracaoLocal < DEBOUNCE_MS) {
            return;
        }
        try {
            remota.escrever(pendente);
            envioPendente.compareAndSet(pendente, null);
            ultimaAlteracaoLocal = relogio.getAsLong();
            falhaDeEnvioNotificada = false;
        } catch (IOException | RuntimeException erro) {
            if (!falhaDeEnvioNotificada) {
                falhaDeEnvioNotificada = true;
                ouvinte.aoFalhar(true, erro);
            }
        }
    }

    private void lerSeUsuarioNaoEstaEditando() {
        if (usuarioEditouRecentemente()) {
            return;
        }
        try {
            SnapshotPlanilha remoto = remota.ler();
            if (envioPendente.get() == null && !usuarioEditouRecentemente()) {
                ouvinte.aoReceberDadosRemotos(remoto);
            }
        } catch (IOException | RuntimeException erro) {
            ouvinte.aoFalhar(false, erro);
        }
    }

    private boolean usuarioEditouRecentemente() {
        return relogio.getAsLong() - ultimaAlteracaoLocal < JANELA_EDICAO_MS;
    }
}
