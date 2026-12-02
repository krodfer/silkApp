package com.example.ufabcirco.ui.tabela;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.ufabcirco.R;
import com.example.ufabcirco.model.Movimento;
import com.example.ufabcirco.model.OrdenacaoMovimentos;
import com.example.ufabcirco.model.Pessoa;
import com.example.ufabcirco.ui.movimento.DetalheMovimentoDialogFragment;
import com.example.ufabcirco.ui.perfil.PerfilDialogFragment;
import com.example.ufabcirco.viewmodel.CircoViewModel;
import com.example.ufabcirco.viewmodel.EventoUnico;

import java.util.List;

public class TabelaFragment extends Fragment
        implements TabelaRenderer.Ouvinte, DialogoDeOrdenacao.Ouvinte {

    private CircoViewModel viewModel;
    private TabelaRenderer renderer;
    private ProgressBar barraDeProgresso;

    private OrdenacaoMovimentos ordenacao = OrdenacaoMovimentos.DIFICULDADE;
    private String termoDeBusca = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle estadoSalvo) {
        return inflater.inflate(R.layout.fragment_tabela, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle estadoSalvo) {
        super.onViewCreated(view, estadoSalvo);
        viewModel = new ViewModelProvider(requireActivity()).get(CircoViewModel.class);
        barraDeProgresso = view.findViewById(R.id.progressBar);
        renderer = new TabelaRenderer(view, this);

        view.findViewById(R.id.fabAddMovimento).setOnClickListener(v ->
                DialogoNovoMovimento.mostrar(requireContext(), getLayoutInflater(), viewModel));
        view.findViewById(R.id.fabSort).setOnClickListener(v ->
                DialogoDeOrdenacao.mostrar(requireContext(), ordenacao, !termoDeBusca.isEmpty(), this));
        view.findViewById(R.id.fabHelp).setOnClickListener(v -> DialogoDeAjuda.mostrar(requireContext()));

        viewModel.getPessoas().observe(getViewLifecycleOwner(), pessoas -> atualizarTabela());
        viewModel.getMovimentos().observe(getViewLifecycleOwner(), movimentos -> atualizarTabela());
        viewModel.getDadosCarregados().observe(getViewLifecycleOwner(), carregados ->
                barraDeProgresso.setVisibility(Boolean.TRUE.equals(carregados) ? View.GONE : View.VISIBLE));
        viewModel.getMensagens().observe(getViewLifecycleOwner(), this::exibirMensagem);
        viewModel.getAtualizacaoDisponivel().observe(getViewLifecycleOwner(), this::exibirAvisoDeAtualizacao);
    }

    @Override
    public void onDestroyView() {
        renderer = null;
        super.onDestroyView();
    }

    private void atualizarTabela() {
        List<Pessoa> pessoas = viewModel.getPessoas().getValue();
        List<Movimento> movimentos = viewModel.getMovimentos().getValue();
        if (renderer == null || pessoas == null || movimentos == null) {
            return;
        }
        List<Movimento> exibidos = ordenacao.ordenar(OrdenacaoMovimentos.filtrarPorNome(movimentos, termoDeBusca));
        renderer.exibir(pessoas, exibidos, pessoa -> viewModel.isInstrutor(pessoa.getNome()));
    }

    private void exibirMensagem(EventoUnico<String> evento) {
        String mensagem = evento != null ? evento.consumir() : null;
        if (mensagem != null) {
            Toast.makeText(requireContext(), mensagem, Toast.LENGTH_LONG).show();
        }
    }

    private void exibirAvisoDeAtualizacao(EventoUnico<String> evento) {
        String versaoInstalada = evento != null ? evento.consumir() : null;
        if (versaoInstalada != null) {
            AvisoDeAtualizacao.mostrar(requireContext(), versaoInstalada);
        }
    }

    @Override
    public void aoEscolherOrdenacao(OrdenacaoMovimentos novaOrdenacao) {
        ordenacao = novaOrdenacao;
        termoDeBusca = "";
        atualizarTabela();
    }

    @Override
    public void aoBuscar(String trecho) {
        termoDeBusca = trecho.trim();
        atualizarTabela();
    }

    @Override
    public void aoTocarNoMovimento(String nomeDoMovimento) {
        DetalheMovimentoDialogFragment.mostrar(getParentFragmentManager(), nomeDoMovimento);
    }

    @Override
    public void aoTocarNaDificuldade(View ancora, String nomeDoMovimento) {
        PopupDeNota.mostrar(ancora, nota -> viewModel.adicionarNota(nomeDoMovimento, nota));
    }

    @Override
    public void aoTocarNaPessoa(String idDaPessoa) {
        PerfilDialogFragment.mostrar(getParentFragmentManager(), idDaPessoa);
    }

    @Override
    public void aoTocarNaCelula(String idDaPessoa, String nomeDoMovimento) {
        viewModel.avancarStatus(idDaPessoa, nomeDoMovimento);
    }

    @Override
    public void aoSegurarCelula(View celula, String idDaPessoa, String nomeDoMovimento) {
        PopupDeStatus.mostrar(celula, status -> viewModel.alterarStatus(idDaPessoa, nomeDoMovimento, status));
    }
}
