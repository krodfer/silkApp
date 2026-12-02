package com.example.ufabcirco.ui.galeria;

import android.graphics.Rect;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ufabcirco.R;
import com.example.ufabcirco.ui.comum.OutlineTextView;
import com.example.ufabcirco.ui.comum.PosicaoCircular;
import com.example.ufabcirco.viewmodel.CircoViewModel;

public class GaleriaFragment extends Fragment {

    private RecyclerView lista;
    private LinearLayoutManager layout;
    private GaleriaAdapter adapter;
    private TitulosFlutuantes titulos;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle estadoSalvo) {
        return inflater.inflate(R.layout.fragment_galeria, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle estadoSalvo) {
        super.onViewCreated(view, estadoSalvo);
        CircoViewModel viewModel = new ViewModelProvider(requireActivity()).get(CircoViewModel.class);

        lista = view.findViewById(R.id.recyclerViewGaleria);
        titulos = new TitulosFlutuantes(
                (OutlineTextView) view.findViewById(R.id.textViewGlobalPostTitleAbove),
                (OutlineTextView) view.findViewById(R.id.textViewGlobalPostTitleCenter),
                (OutlineTextView) view.findViewById(R.id.textViewGlobalPostTitleBelow));

        adapter = new GaleriaAdapter();
        layout = new LinearLayoutManager(requireContext());
        lista.setLayoutManager(layout);
        lista.setAdapter(adapter);
        lista.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                manterNoMeioDaListaVirtual();
                titulos.atualizar(layout, adapter, encontrarPosicaoCentral());
            }

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int estado) {
                if (estado == RecyclerView.SCROLL_STATE_IDLE) {
                    adapter.definirPosicaoTocando(encontrarPosicaoCentral());
                }
            }
        });

        viewModel.getPostagens().observe(getViewLifecycleOwner(), postagens -> {
            adapter.setPostagens(postagens);
            if (!postagens.isEmpty()) {
                lista.scrollToPosition(PosicaoCircular.posicaoInicial(postagens.size()));
            }
        });
    }

    private void manterNoMeioDaListaVirtual() {
        int quantidade = adapter.getQuantidade();
        int primeira = layout.findFirstVisibleItemPosition();
        int ultima = layout.findLastVisibleItemPosition();
        if (quantidade > 0 && primeira != RecyclerView.NO_POSITION
                && PosicaoCircular.estaPertoDasPontas(primeira, ultima, quantidade)) {
            lista.scrollToPosition(PosicaoCircular.recentralizar(primeira, quantidade));
        }
    }

    private int encontrarPosicaoCentral() {
        int centro = lista.getHeight() / 2;
        Rect visivel = new Rect();
        for (int i = 0; i < layout.getChildCount(); i++) {
            View filho = layout.getChildAt(i);
            if (filho != null) {
                filho.getGlobalVisibleRect(visivel);
                if (visivel.top <= centro && visivel.bottom >= centro) {
                    return layout.getPosition(filho);
                }
            }
        }
        return RecyclerView.NO_POSITION;
    }

    @Override
    public void onDestroyView() {
        lista.clearOnScrollListeners();
        super.onDestroyView();
    }
}
