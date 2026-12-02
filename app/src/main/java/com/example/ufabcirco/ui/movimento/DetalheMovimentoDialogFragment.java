package com.example.ufabcirco.ui.movimento;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.example.ufabcirco.R;
import com.example.ufabcirco.model.Movimento;
import com.example.ufabcirco.viewmodel.CircoViewModel;

import java.util.Optional;

public class DetalheMovimentoDialogFragment extends DialogFragment {
    private static final String TAG = "DetalheMovimentoDialogFragment";
    private static final String ARGUMENTO_NOME = "nomeDoMovimento";

    private CircoViewModel viewModel;
    private CarrosselDeMidia carrossel;

    public static void mostrar(FragmentManager gerenciador, String nomeDoMovimento) {
        DetalheMovimentoDialogFragment dialogo = new DetalheMovimentoDialogFragment();
        Bundle argumentos = new Bundle();
        argumentos.putString(ARGUMENTO_NOME, nomeDoMovimento);
        dialogo.setArguments(argumentos);
        dialogo.show(gerenciador, TAG);
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            getDialog().getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle estadoSalvo) {
        return inflater.inflate(R.layout.fragment_movimento_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle estadoSalvo) {
        super.onViewCreated(view, estadoSalvo);
        viewModel = new ViewModelProvider(requireActivity()).get(CircoViewModel.class);

        Optional<Movimento> movimento = viewModel.buscarMovimentoPorNome(
                requireArguments().getString(ARGUMENTO_NOME, ""));
        if (!movimento.isPresent()) {
            dismiss();
            return;
        }

        exibirCabecalho(view, movimento.get());
        carrossel = new CarrosselDeMidia(this, view, movimento.get());
        carrossel.iniciar();
        new SecoesDaDescricao(view, this::abrirOutroMovimento).exibir(movimento.get().getDescricao());
    }

    private void exibirCabecalho(View view, Movimento movimento) {
        ((TextView) view.findViewById(R.id.textViewMovimentoTitle)).setText(movimento.getNome());
        ((TextView) view.findViewById(R.id.textViewMovimentoTipo)).setText(movimento.getTipo().getRotulo());
        ((RatingBar) view.findViewById(R.id.ratingBarDifficulty)).setRating((float) movimento.getMediaDificuldade());
        ((TextView) view.findViewById(R.id.textViewDifficultyLabel)).setText(movimento.getNivelDificuldade().getRotulo());
    }

    private void abrirOutroMovimento(String nome) {
        Optional<Movimento> destino = viewModel.buscarMovimentoPorNome(nome);
        if (destino.isPresent()) {
            FragmentManager gerenciador = getParentFragmentManager();
            dismiss();
            mostrar(gerenciador, destino.get().getNome());
        } else {
            Toast.makeText(requireContext(), getString(R.string.movimento_nao_encontrado, nome),
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onStop() {
        if (carrossel != null) {
            carrossel.pausar();
        }
        super.onStop();
    }

    @Override
    public void onDestroyView() {
        if (carrossel != null) {
            carrossel.liberar();
            carrossel = null;
        }
        super.onDestroyView();
    }
}
