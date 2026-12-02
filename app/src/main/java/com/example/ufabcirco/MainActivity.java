package com.example.ufabcirco;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.example.ufabcirco.ui.principal.AbaPrincipal;
import com.example.ufabcirco.ui.principal.AbasPagerAdapter;
import com.example.ufabcirco.viewmodel.CircoViewModel;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainActivity extends AppCompatActivity {

    private CircoViewModel viewModel;

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        setContentView(R.layout.activity_main);
        viewModel = new ViewModelProvider(this).get(CircoViewModel.class);

        ViewPager2 paginador = findViewById(R.id.viewPagerMain);
        TabLayout abas = findViewById(R.id.tabLayout);

        abas.setTabIconTint(null);
        paginador.setAdapter(new AbasPagerAdapter(getSupportFragmentManager(), getLifecycle()));
        paginador.setUserInputEnabled(false);

        new TabLayoutMediator(abas, paginador, (aba, posicao) ->
                aba.setCustomView(criarVisualDaAba(AbaPrincipal.values()[posicao]))).attach();

        paginador.setCurrentItem(AbaPrincipal.TABELA.ordinal(), false);
    }

    private View criarVisualDaAba(AbaPrincipal aba) {
        View visual = getLayoutInflater().inflate(R.layout.item_aba_custom, null);
        ((TextView) visual.findViewById(R.id.tabText)).setText(aba.getIdDoTitulo());
        ((ImageView) visual.findViewById(R.id.tabIcon)).setImageResource(aba.getIdDoIcone());
        return visual;
    }

    @Override
    protected void onStart() {
        super.onStart();
        viewModel.iniciarSincronizacao();
    }

    @Override
    protected void onStop() {
        viewModel.pararSincronizacao();
        super.onStop();
    }
}
