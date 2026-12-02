package com.example.ufabcirco.viewmodel;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ufabcirco.BuildConfig;
import com.example.ufabcirco.data.ConectividadeAndroid;
import com.example.ufabcirco.data.ConectividadeRede;
import com.example.ufabcirco.data.ConfiguracaoPlanilha;
import com.example.ufabcirco.data.InfoPlanilha;
import com.example.ufabcirco.data.PlanilhaConversor;
import com.example.ufabcirco.data.PlanilhaGoogleSheets;
import com.example.ufabcirco.data.PlanilhaRemota;
import com.example.ufabcirco.data.PostagensFixas;
import com.example.ufabcirco.data.SincronizadorPlanilha;
import com.example.ufabcirco.data.SnapshotPlanilha;
import com.example.ufabcirco.model.CadastroDePessoas;
import com.example.ufabcirco.model.CatalogoDeMovimentos;
import com.example.ufabcirco.model.FilaDePessoas;
import com.example.ufabcirco.model.FontePostagens;
import com.example.ufabcirco.model.GaleriaDePostagens;
import com.example.ufabcirco.model.Movimento;
import com.example.ufabcirco.model.Pessoa;
import com.example.ufabcirco.model.Postagem;
import com.example.ufabcirco.model.ResultadoOperacao;
import com.example.ufabcirco.model.StatusMovimento;
import com.example.ufabcirco.model.TipoMovimento;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class CircoViewModel extends AndroidViewModel implements SincronizadorPlanilha.Ouvinte {
    private static final String TAG = "CircoViewModel";

    private final CadastroDePessoas cadastro = new CadastroDePessoas();
    private final CatalogoDeMovimentos catalogo = new CatalogoDeMovimentos();
    private final FilaDePessoas fila = new FilaDePessoas();

    private final SincronizadorPlanilha sincronizador;
    private final Handler handlerPrincipal = new Handler(Looper.getMainLooper());
    private final String versaoDoApp;

    private InfoPlanilha info = InfoPlanilha.vazia();
    private Set<String> nomesDosInstrutores = Collections.emptySet();
    private boolean avisoDeVersaoEmitido = false;
    private long ultimaAlteracaoLocalMs = 0;

    private final MutableLiveData<List<Pessoa>> pessoas = new MutableLiveData<>(Collections.<Pessoa>emptyList());
    private final MutableLiveData<List<Movimento>> movimentos = new MutableLiveData<>(Collections.<Movimento>emptyList());
    private final MutableLiveData<List<Pessoa>> filaPublicada = new MutableLiveData<>(Collections.<Pessoa>emptyList());
    private final MutableLiveData<String> idPessoaSelecionada = new MutableLiveData<>();
    private final MutableLiveData<EventoUnico<String>> perfilSolicitado = new MutableLiveData<>();
    private final MutableLiveData<EventoUnico<String>> mensagens = new MutableLiveData<>();
    private final MutableLiveData<EventoUnico<String>> atualizacaoDisponivel = new MutableLiveData<>();
    private final MutableLiveData<Boolean> dadosCarregados = new MutableLiveData<>(false);
    private final MutableLiveData<List<Postagem>> postagens = new MutableLiveData<>();

    public CircoViewModel(@NonNull Application aplicacao) {
        this(aplicacao,
                new PlanilhaGoogleSheets(
                        new ConfiguracaoPlanilha(BuildConfig.API_KEY, BuildConfig.GOOGLE_SHEETS_SERVICE_KEY),
                        new PlanilhaConversor(BuildConfig.VERSION_NAME)),
                new ConectividadeAndroid(aplicacao),
                new PostagensFixas(),
                BuildConfig.VERSION_NAME);
    }

    CircoViewModel(@NonNull Application aplicacao, PlanilhaRemota planilha, ConectividadeRede rede,
                   FontePostagens fontePostagens, String versaoDoApp) {
        super(aplicacao);
        this.versaoDoApp = versaoDoApp;
        this.sincronizador = new SincronizadorPlanilha(planilha, rede, this);
        this.postagens.setValue(new GaleriaDePostagens(fontePostagens).embaralhadas());
    }

    public LiveData<List<Pessoa>> getPessoas() { return pessoas; }
    public LiveData<List<Movimento>> getMovimentos() { return movimentos; }
    public LiveData<List<Pessoa>> getFila() { return filaPublicada; }
    public LiveData<String> getIdPessoaSelecionada() { return idPessoaSelecionada; }
    public LiveData<EventoUnico<String>> getPerfilSolicitado() { return perfilSolicitado; }
    public LiveData<EventoUnico<String>> getMensagens() { return mensagens; }
    public LiveData<EventoUnico<String>> getAtualizacaoDisponivel() { return atualizacaoDisponivel; }
    public LiveData<Boolean> getDadosCarregados() { return dadosCarregados; }
    public LiveData<List<Postagem>> getPostagens() { return postagens; }

    public Optional<Pessoa> buscarPessoaPorId(String id) {
        return cadastro.buscarPorId(id);
    }

    public List<Pessoa> buscarPessoasPorNome(String trecho) {
        return cadastro.buscarPorNomeParcial(trecho);
    }

    public Optional<Movimento> buscarMovimentoPorNome(String nome) {
        return catalogo.buscarPorNome(nome);
    }

    public boolean isInstrutor(String nomeDaPessoa) {
        return nomesDosInstrutores.contains(nomeDaPessoa);
    }

    public ResultadoOperacao adicionarMovimento(String nome, TipoMovimento tipo, int notaInicial,
                                                String texto, List<String> variantes) {
        ResultadoOperacao resultado = catalogo.adicionar(Movimento.novo(nome, tipo, notaInicial, texto, variantes));
        if (resultado == ResultadoOperacao.SUCESSO) {
            movimentos.setValue(catalogo.getTodos());
            registrarAlteracaoLocal();
        }
        return resultado;
    }

    public void adicionarNota(String nomeDoMovimento, int nota) {
        if (catalogo.adicionarNota(nomeDoMovimento, nota)) {
            movimentos.setValue(catalogo.getTodos());
            registrarAlteracaoLocal();
        }
    }

    public void alterarStatus(String idDaPessoa, String nomeDoMovimento, StatusMovimento status) {
        Optional<Pessoa> atualizada = cadastro.atualizarStatus(idDaPessoa, nomeDoMovimento, status);
        if (atualizada.isPresent()) {
            fila.atualizarVersao(atualizada.get());
            pessoas.setValue(cadastro.getTodas());
            filaPublicada.setValue(fila.getPessoas());
            registrarAlteracaoLocal();
        }
    }

    public void avancarStatus(String idDaPessoa, String nomeDoMovimento) {
        Optional<Pessoa> pessoa = cadastro.buscarPorId(idDaPessoa);
        if (pessoa.isPresent()) {
            alterarStatus(idDaPessoa, nomeDoMovimento, pessoa.get().getStatus(nomeDoMovimento).proximo());
        }
    }

    public ResultadoOperacao cadastrarPessoaNaFila(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            return ResultadoOperacao.INVALIDO;
        }
        if (cadastro.existeComNome(nome)) {
            return ResultadoOperacao.DUPLICADO_NO_CADASTRO;
        }
        fila.adicionar(cadastro.cadastrar(nome));
        pessoas.setValue(cadastro.getTodas());
        filaPublicada.setValue(fila.getPessoas());
        registrarAlteracaoLocal();
        return ResultadoOperacao.SUCESSO;
    }

    public ResultadoOperacao adicionarNaFila(Pessoa pessoa) {
        ResultadoOperacao resultado = fila.adicionar(pessoa);
        if (resultado == ResultadoOperacao.SUCESSO) {
            cadastro.moverParaTopo(pessoa.getId());
            pessoas.setValue(cadastro.getTodas());
            filaPublicada.setValue(fila.getPessoas());
            registrarAlteracaoLocal();
        }
        return resultado;
    }

    public void removerDaFila(Pessoa pessoa) {
        if (pessoa != null && fila.remover(pessoa.getId())) {
            filaPublicada.setValue(fila.getPessoas());
            if (pessoa.getId().equals(idPessoaSelecionada.getValue())) {
                idPessoaSelecionada.setValue(null);
            }
        }
    }

    public void reordenarFila(List<Pessoa> novaOrdem) {
        if (fila.reordenar(novaOrdem)) {
            filaPublicada.setValue(fila.getPessoas());
        }
    }

    public void selecionarPessoa(Pessoa pessoa) {
        if (pessoa == null) {
            idPessoaSelecionada.setValue(null);
        } else if (pessoa.getId().equals(idPessoaSelecionada.getValue())) {
            perfilSolicitado.setValue(new EventoUnico<>(pessoa.getId()));
        } else {
            idPessoaSelecionada.setValue(pessoa.getId());
        }
    }

    public void iniciarSincronizacao() {
        sincronizador.iniciar();
    }
    public void pararSincronizacao() {
        sincronizador.parar();
    }

    @Override
    protected void onCleared() {
        sincronizador.parar();
    }

    private void registrarAlteracaoLocal() {
        ultimaAlteracaoLocalMs = System.currentTimeMillis();
        sincronizador.registrarAlteracaoLocal(new SnapshotPlanilha(cadastro.getTodas(), catalogo.getTodos(), info));
    }

    @Override
    public void aoReceberDadosRemotos(SnapshotPlanilha snapshot) {
        handlerPrincipal.post(() -> aplicarDadosRemotos(snapshot));
    }

    @Override
    public void aoFalhar(boolean aoEscrever, Exception causa) {
        Log.w(TAG, aoEscrever ? "Falha ao enviar para a planilha" : "Falha ao ler a planilha", causa);
        if (aoEscrever) {
            handlerPrincipal.post(() -> mensagens.setValue(
                    new EventoUnico<>("Erro ao sincronizar: " + causa.getMessage())));
        }
    }

    private void aplicarDadosRemotos(SnapshotPlanilha remoto) {
        boolean usuarioEditandoAgora = System.currentTimeMillis() - ultimaAlteracaoLocalMs
                < SincronizadorPlanilha.JANELA_EDICAO_MS;
        if (usuarioEditandoAgora) {
            return;
        }
        dadosCarregados.setValue(true);
        verificarVersao(remoto.getInfo());

        SnapshotPlanilha atual = new SnapshotPlanilha(cadastro.getTodas(), catalogo.getTodos(), info);
        if (atual.equals(remoto)) {
            return;
        }
        info = remoto.getInfo();
        nomesDosInstrutores = info.getInstrutores();
        cadastro.substituirTodas(remoto.getPessoas());
        catalogo.substituirTodos(remoto.getMovimentos());
        fila.atualizarVersoes(cadastro.getTodas());

        pessoas.setValue(cadastro.getTodas());
        movimentos.setValue(catalogo.getTodos());
        filaPublicada.setValue(fila.getPessoas());
    }

    private void verificarVersao(InfoPlanilha infoRemota) {
        if (avisoDeVersaoEmitido) {
            return;
        }
        String versaoDaPlanilha = infoRemota.getVersaoRemota();
        String versaoInstalada = versaoDoApp.replace("versao", "").trim();
        if (!versaoDaPlanilha.isEmpty() && !versaoDaPlanilha.equals(versaoInstalada)) {
            avisoDeVersaoEmitido = true;
            atualizacaoDisponivel.setValue(new EventoUnico<>(versaoDoApp));
        }
    }
}
