package com.example.ufabcirco.ui.principal;

import androidx.fragment.app.Fragment;

import com.example.ufabcirco.R;
import com.example.ufabcirco.ui.fila.FilaFragment;
import com.example.ufabcirco.ui.galeria.GaleriaFragment;
import com.example.ufabcirco.ui.horarios.HorariosFragment;
import com.example.ufabcirco.ui.tabela.TabelaFragment;

public enum AbaPrincipal {
    FILA(R.string.aba_fila, R.drawable.ic_fila) {
        @Override
        public Fragment criarFragment() {
            return new FilaFragment();
        }
    },
    TABELA(R.string.aba_tabela, R.drawable.ic_tabela) {
        @Override
        public Fragment criarFragment() {
            return new TabelaFragment();
        }
    },
    HORARIOS(R.string.aba_horarios, R.drawable.ic_horarios) {
        @Override
        public Fragment criarFragment() {
            return new HorariosFragment();
        }
    },
    GALERIA(R.string.aba_galeria, R.drawable.ic_galeria) {
        @Override
        public Fragment criarFragment() {
            return new GaleriaFragment();
        }
    };

    private final int idDoTitulo;
    private final int idDoIcone;

    AbaPrincipal(int idDoTitulo, int idDoIcone) {
        this.idDoTitulo = idDoTitulo;
        this.idDoIcone = idDoIcone;
    }

    public int getIdDoTitulo() {
        return idDoTitulo;
    }
    public int getIdDoIcone() {
        return idDoIcone;
    }

    public abstract Fragment criarFragment();
}
