package com.example.ufabcirco.ui.principal;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class AbasPagerAdapter extends FragmentStateAdapter {

    public AbasPagerAdapter(@NonNull FragmentManager gerenciador, @NonNull Lifecycle ciclo) {
        super(gerenciador, ciclo);
    }

    @NonNull
    @Override
    public Fragment createFragment(int posicao) {
        return AbaPrincipal.values()[posicao].criarFragment();
    }

    @Override
    public int getItemCount() {
        return AbaPrincipal.values().length;
    }
}
