package com.example.ufabcirco.ui.comum;

import com.example.ufabcirco.R;
import com.example.ufabcirco.model.StatusMovimento;
import com.example.ufabcirco.model.TipoMovimento;

public final class Paleta {
    public static final int ROXO = 0xFF56114B;
    public static final int ROXO_TRANSLUCIDO = 0xCC56114B;
    public static final int ROXO_DICA_DE_CAMPO = 0x9956114B;
    public static final int CREME = 0xFFF7ECE0;
    public static final int INSTRUTOR = 0xFF800080;
    public static final int BRANCO = 0xFFFFFFFF;
    public static final int PRETO = 0xFF000000;
    public static final int TEXTO_DE_AJUDA = 0xFF333333;

    private Paleta() {
    }

    public static int corDoStatus(StatusMovimento status) {
        switch (status) {
            case JA_FEZ: return 0xFFFFFF00;
            case APRENDEU: return 0xFF45AAF7;
            case NAO_CONSEGUE: return 0xFFFA5F5F;
            default: return BRANCO;
        }
    }

    public static int corDoChipNaFila(StatusMovimento status) {
        return status == StatusMovimento.JA_FEZ ? 0xFFFFFF00 : 0xFF00FF00;
    }

    public static int corDoTipoNaTabela(TipoMovimento tipo) {
        switch (tipo) {
            case SUBIDA: return 0xFF00FF00;
            case TRAVA: return 0xFFC9FFC9;
            case FIGURA: return 0xFFF037A6;
            case GIRO: return 0xFFFED8B1;
            case QUEDA: return 0xFFFF7700;
            default: return BRANCO;
        }
    }

    public static int corDoTipoNaLegenda(TipoMovimento tipo) {
        switch (tipo) {
            case SUBIDA: return 0xFF00FF00;
            case TRAVA: return 0xFF90EE90;
            case FIGURA: return 0xFFFF69B4;
            case GIRO: return 0xFFFED8B1;
            case QUEDA: return 0xFFFF7700;
            default: return PRETO;
        }
    }

    public static int iconeDoStatus(StatusMovimento status) {
        switch (status) {
            case JA_FEZ: return R.drawable.ic_status_ja_fez;
            case APRENDEU: return R.drawable.ic_status_aprendeu;
            case NAO_CONSEGUE: return R.drawable.ic_status_nao_consegue;
            default: return 0;
        }
    }
}
