package com.example.ufabcirco.ui.fila;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ufabcirco.R;
import com.example.ufabcirco.model.Pessoa;
import com.example.ufabcirco.model.ResultadoOperacao;
import com.example.ufabcirco.ui.comum.CircoDialogBuilder;
import com.example.ufabcirco.ui.comum.CorPastel;
import com.example.ufabcirco.ui.comum.PosicaoCircular;
import com.example.ufabcirco.ui.perfil.PerfilDialogFragment;
import com.example.ufabcirco.viewmodel.CircoViewModel;
import com.example.ufabcirco.viewmodel.EventoUnico;

import java.util.List;

public class FilaFragment extends Fragment implements FilaAdapter.Acoes, ArrastarParaReordenarCallback.Ouvinte {

    private CircoViewModel viewModel;
    private FilaAdapter adapter;
    private RecyclerView listaDaFila;
    private TextView textoDeFilaVazia;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle estadoSalvo) {
        return inflater.inflate(R.layout.fragment_fila, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle estadoSalvo) {
        super.onViewCreated(view, estadoSalvo);
        viewModel = new ViewModelProvider(requireActivity()).get(CircoViewModel.class);

        listaDaFila = view.findViewById(R.id.recyclerViewFila);
        textoDeFilaVazia = view.findViewById(R.id.textViewEmptyFila);

        adapter = new FilaAdapter(this);
        listaDaFila.setLayoutManager(new LinearLayoutManager(requireContext()));
        listaDaFila.setAdapter(adapter);
        new ItemTouchHelper(new ArrastarParaReordenarCallback(adapter, this)).attachToRecyclerView(listaDaFila);

        view.findViewById(R.id.fabAddPessoa).setOnClickListener(v -> mostrarDialogoAdicionarPessoa());
        observarViewModel();
    }

    private void observarViewModel() {
        viewModel.getFila().observe(getViewLifecycleOwner(), this::exibirFila);

        viewModel.getIdPessoaSelecionada().observe(getViewLifecycleOwner(), id ->
                adapter.setSelecao(id, id != null ? CorPastel.aleatoria() : android.graphics.Color.TRANSPARENT));

        viewModel.getPerfilSolicitado().observe(getViewLifecycleOwner(), evento -> {
            String idDaPessoa = evento != null ? evento.consumir() : null;
            if (idDaPessoa != null) {
                PerfilDialogFragment.mostrar(getParentFragmentManager(), idDaPessoa);
            }
        });

        viewModel.getMensagens().observe(getViewLifecycleOwner(), this::exibirMensagem);
    }

    private void exibirFila(List<Pessoa> fila) {
        boolean estavaVazia = adapter.isVazio();
        adapter.setPessoas(fila);

        boolean semPessoas = fila.isEmpty();
        textoDeFilaVazia.setText(R.string.fila_vazia);
        textoDeFilaVazia.setVisibility(semPessoas ? View.VISIBLE : View.GONE);
        listaDaFila.setVisibility(semPessoas ? View.GONE : View.VISIBLE);

        if (estavaVazia && !semPessoas) {
            listaDaFila.scrollToPosition(PosicaoCircular.posicaoInicial(fila.size()));
        }
    }

    private void exibirMensagem(EventoUnico<String> evento) {
        String mensagem = evento != null ? evento.consumir() : null;
        if (mensagem != null) {
            Toast.makeText(requireContext(), mensagem, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void aoTocar(Pessoa pessoa) {
        viewModel.selecionarPessoa(pessoa);
    }

    @Override
    public void aoRemover(Pessoa pessoa) {
        viewModel.removerDaFila(pessoa);
    }

    @Override
    public void aoSoltarComNovaOrdem(List<Pessoa> novaOrdem) {
        viewModel.reordenarFila(novaOrdem);
    }

    @Override
    public void aoDeslizarParaRemover(Pessoa pessoa) {
        viewModel.removerDaFila(pessoa);
        Toast.makeText(requireContext(), getString(R.string.pessoa_removida, pessoa.getNome()),
                Toast.LENGTH_SHORT).show();
    }

    private void mostrarDialogoAdicionarPessoa() {
        AlertDialog.Builder construtor = CircoDialogBuilder.criar(requireContext(),
                getString(R.string.titulo_adicionar_pessoa));
        View conteudo = getLayoutInflater().inflate(R.layout.dialog_add_pessoa, null);
        EditText campoNome = conteudo.findViewById(R.id.editTextNomePessoa);

        construtor.setView(conteudo);
        construtor.setPositiveButton(R.string.adicionar, (dialogo, botao) ->
                tratarNomeDigitado(campoNome.getText().toString().trim()));
        construtor.setNegativeButton(R.string.cancelar, null);
        CircoDialogBuilder.mostrar(construtor);
    }

    private void tratarNomeDigitado(String nomeParcial) {
        if (nomeParcial.isEmpty()) {
            return;
        }
        List<Pessoa> encontradas = viewModel.buscarPessoasPorNome(nomeParcial);
        if (encontradas.isEmpty()) {
            mostrarDialogoCriarPessoa(nomeParcial);
        } else if (encontradas.size() == 1) {
            adicionarNaFila(encontradas.get(0));
        } else {
            mostrarDialogoEscolherPessoa(encontradas);
        }
    }

    private void mostrarDialogoCriarPessoa(String nome) {
        AlertDialog.Builder construtor = CircoDialogBuilder.criar(requireContext(),
                getString(R.string.titulo_pessoa_nao_encontrada));
        construtor.setMessage(getString(R.string.pergunta_criar_pessoa, nome));
        construtor.setPositiveButton(R.string.sim_criar, (dialogo, botao) ->
                viewModel.cadastrarPessoaNaFila(nome));
        construtor.setNegativeButton(R.string.nao, null);
        CircoDialogBuilder.mostrar(construtor);
    }

    private void mostrarDialogoEscolherPessoa(List<Pessoa> candidatas) {
        String[] nomes = new String[candidatas.size()];
        for (int i = 0; i < nomes.length; i++) {
            nomes[i] = candidatas.get(i).getNome();
        }
        AlertDialog.Builder construtor = CircoDialogBuilder.criar(requireContext(),
                getString(R.string.titulo_selecione_pessoa));
        construtor.setItems(nomes, (dialogo, indice) -> adicionarNaFila(candidatas.get(indice)));
        construtor.setNegativeButton(R.string.cancelar, null);
        CircoDialogBuilder.mostrar(construtor);
    }

    private void adicionarNaFila(Pessoa pessoa) {
        ResultadoOperacao resultado = viewModel.adicionarNaFila(pessoa);
        int mensagem;
        switch (resultado) {
            case SUCESSO:
                mensagem = R.string.pessoa_adicionada_na_fila;
                break;
            case DUPLICADO_NA_FILA:
                mensagem = R.string.pessoa_ja_esta_na_fila;
                break;
            default:
                mensagem = R.string.pessoa_invalida;
                break;
        }
        Toast.makeText(requireContext(), getString(mensagem, pessoa.getNome()), Toast.LENGTH_SHORT).show();
    }
}
