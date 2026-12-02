package com.example.ufabcirco.ui.tabela;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.ufabcirco.R;
import com.example.ufabcirco.model.Movimento;
import com.example.ufabcirco.model.Pessoa;
import com.example.ufabcirco.model.StatusMovimento;
import com.example.ufabcirco.ui.comum.Dimensoes;
import com.example.ufabcirco.ui.comum.OutlineTextView;
import com.example.ufabcirco.ui.comum.Paleta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

final class TabelaRenderer {
    interface Ouvinte {
        void aoTocarNoMovimento(String nomeDoMovimento);

        void aoTocarNaDificuldade(View ancora, String nomeDoMovimento);

        void aoTocarNaPessoa(String idDaPessoa);

        void aoTocarNaCelula(String idDaPessoa, String nomeDoMovimento);

        void aoSegurarCelula(View celula, String idDaPessoa, String nomeDoMovimento);
    }

    private static final int LARGURA_MOVIMENTO_DP = 200;
    private static final int LARGURA_DIFICULDADE_DP = 80;
    private static final int LARGURA_PESSOA_DP = 150;
    private static final int ALTURA_CELULA_DP = 45;
    private static final int MARGEM_DP = 1;
    private static final float LARGURA_CONTORNO_PX = 4f;
    private static final String SEPARADOR = "\u0000";

    private final Context contexto;
    private final Ouvinte ouvinte;

    private final LinearLayout colunaDeMovimentos;
    private final LinearLayout colunaDeDificuldades;
    private final LinearLayout colunaDeDados;
    private final LinearLayout cabecalho;
    private final HorizontalScrollView rolagemHorizontal;
    private final ScrollView rolagemVertical;

    private final Map<String, TextView> celulasDeStatus = new HashMap<>();
    private final Map<String, TextView> celulasDeDificuldade = new HashMap<>();
    private List<String> assinaturaExibida = null;

    TabelaRenderer(View raiz, Ouvinte ouvinte) {
        this.contexto = raiz.getContext();
        this.ouvinte = ouvinte;
        colunaDeMovimentos = raiz.findViewById(R.id.fixedMoveListContainer);
        colunaDeDificuldades = raiz.findViewById(R.id.difficultyColumnContainer);
        colunaDeDados = raiz.findViewById(R.id.dataColumnsContainer);
        cabecalho = raiz.findViewById(R.id.headerNamesContainer);
        rolagemHorizontal = raiz.findViewById(R.id.mainHorizontalScrollview);
        rolagemVertical = raiz.findViewById(R.id.mainTableScrollView);
        sincronizarRolagens(raiz);
    }

    private void sincronizarRolagens(View raiz) {
        ScrollView colunaFixa = raiz.findViewById(R.id.fixedMoveColumnScrollView);
        HorizontalScrollView rolagemDoCabecalho = raiz.findViewById(R.id.headerNamesScrollView);

        colunaFixa.setOnScrollChangeListener((v, x, y, antigoX, antigoY) -> rolagemVertical.scrollTo(x, y));
        rolagemVertical.setOnScrollChangeListener((v, x, y, antigoX, antigoY) -> colunaFixa.scrollTo(x, y));
        if (rolagemDoCabecalho != null) {
            rolagemHorizontal.setOnScrollChangeListener((v, x, y, antigoX, antigoY) ->
                    rolagemDoCabecalho.scrollTo(x, 0));
        }
    }

    void exibir(List<Pessoa> pessoas, List<Movimento> movimentos, Predicate<Pessoa> isInstrutor) {
        List<String> assinatura = calcularAssinatura(pessoas, movimentos, isInstrutor);
        if (assinatura.equals(assinaturaExibida)) {
            atualizarConteudo(pessoas, movimentos);
        } else {
            reconstruir(pessoas, movimentos, isInstrutor);
            assinaturaExibida = assinatura;
        }
    }

    private static List<String> calcularAssinatura(List<Pessoa> pessoas, List<Movimento> movimentos,
                                                   Predicate<Pessoa> isInstrutor) {
        List<String> assinatura = new ArrayList<>();
        for (Pessoa pessoa : pessoas) {
            assinatura.add("P" + pessoa.getId() + (isInstrutor.test(pessoa) ? "*" : ""));
        }
        for (Movimento movimento : movimentos) {
            assinatura.add("M" + movimento.getNome());
        }
        return assinatura;
    }

    private void atualizarConteudo(List<Pessoa> pessoas, List<Movimento> movimentos) {
        for (Movimento movimento : movimentos) {
            TextView dificuldade = celulasDeDificuldade.get(movimento.getNome());
            if (dificuldade != null) {
                dificuldade.setText(textoDaDificuldade(movimento));
            }
            for (Pessoa pessoa : pessoas) {
                TextView celula = celulasDeStatus.get(chave(pessoa.getId(), movimento.getNome()));
                if (celula != null) {
                    aplicarStatus(celula, pessoa.getStatus(movimento.getNome()));
                }
            }
        }
    }

    private void reconstruir(List<Pessoa> pessoas, List<Movimento> movimentos, Predicate<Pessoa> isInstrutor) {
        int rolagemX = rolagemHorizontal.getScrollX();
        int rolagemY = rolagemVertical.getScrollY();

        colunaDeMovimentos.removeAllViews();
        colunaDeDificuldades.removeAllViews();
        colunaDeDados.removeAllViews();
        cabecalho.removeAllViews();
        celulasDeStatus.clear();
        celulasDeDificuldade.clear();

        construirCabecalho(pessoas, isInstrutor);
        for (Movimento movimento : movimentos) {
            colunaDeMovimentos.addView(criarCelulaDoMovimento(movimento));
            colunaDeDificuldades.addView(criarCelulaDeDificuldade(movimento));
            colunaDeDados.addView(criarLinhaDeStatus(movimento, pessoas));
        }

        rolagemHorizontal.post(() -> rolagemHorizontal.scrollTo(rolagemX, 0));
        rolagemVertical.post(() -> rolagemVertical.scrollTo(0, rolagemY));
    }

    private void construirCabecalho(List<Pessoa> pessoas, Predicate<Pessoa> isInstrutor) {
        TextView estrela = criarCelulaBase(LARGURA_DIFICULDADE_DP);
        estrela.setText("⭐");
        estrela.setTextSize(24);
        cabecalho.addView(estrela);

        for (Pessoa pessoa : pessoas) {
            TextView nome = criarCelulaBase(LARGURA_PESSOA_DP);
            nome.setText(pessoa.getNome());
            if (isInstrutor.test(pessoa)) {
                nome.setTextColor(Paleta.INSTRUTOR);
                nome.setShadowLayer(2.5f, 0, 0, Paleta.PRETO);
            }
            String id = pessoa.getId();
            nome.setOnClickListener(v -> ouvinte.aoTocarNaPessoa(id));
            cabecalho.addView(nome);
        }
    }

    private View criarCelulaDoMovimento(Movimento movimento) {
        OutlineTextView celula = new OutlineTextView(contexto);
        celula.setLayoutParams(parametros(LARGURA_MOVIMENTO_DP));
        celula.setGravity(Gravity.CENTER);
        int padding = Dimensoes.dp(contexto, 4);
        celula.setPadding(padding, padding, padding, padding);
        celula.setBackgroundColor(Paleta.BRANCO);
        celula.setText(movimento.getNome());
        celula.setTextColor(Paleta.corDoTipoNaTabela(movimento.getTipo()));
        celula.setOutlineColor(Paleta.PRETO);
        celula.setOutlineWidth(LARGURA_CONTORNO_PX);
        String nome = movimento.getNome();
        celula.setOnClickListener(v -> ouvinte.aoTocarNoMovimento(nome));
        return celula;
    }

    private View criarCelulaDeDificuldade(Movimento movimento) {
        TextView celula = criarCelulaBase(LARGURA_DIFICULDADE_DP);
        celula.setText(textoDaDificuldade(movimento));
        String nome = movimento.getNome();
        celula.setOnClickListener(v -> ouvinte.aoTocarNaDificuldade(v, nome));
        celulasDeDificuldade.put(nome, celula);
        return celula;
    }

    private View criarLinhaDeStatus(Movimento movimento, List<Pessoa> pessoas) {
        LinearLayout linha = new LinearLayout(contexto);
        linha.setOrientation(LinearLayout.HORIZONTAL);
        String nomeDoMovimento = movimento.getNome();

        for (Pessoa pessoa : pessoas) {
            TextView celula = new TextView(contexto);
            celula.setLayoutParams(parametros(LARGURA_PESSOA_DP));
            celula.setGravity(Gravity.CENTER);
            celula.setTextColor(Paleta.PRETO);
            celula.setBackgroundResource(R.drawable.cell_border);
            aplicarStatus(celula, pessoa.getStatus(nomeDoMovimento));

            String idDaPessoa = pessoa.getId();
            celula.setOnClickListener(v -> ouvinte.aoTocarNaCelula(idDaPessoa, nomeDoMovimento));
            celula.setOnLongClickListener(v -> {
                ouvinte.aoSegurarCelula(v, idDaPessoa, nomeDoMovimento);
                return true;
            });

            celulasDeStatus.put(chave(idDaPessoa, nomeDoMovimento), celula);
            linha.addView(celula);
        }
        return linha;
    }

    private TextView criarCelulaBase(int larguraDp) {
        TextView celula = new TextView(contexto);
        celula.setLayoutParams(parametros(larguraDp));
        celula.setGravity(Gravity.CENTER);
        int padding = Dimensoes.dp(contexto, 4);
        celula.setPadding(padding, padding, padding, padding);
        celula.setBackgroundColor(Paleta.BRANCO);
        celula.setTextColor(Paleta.PRETO);
        return celula;
    }

    private LinearLayout.LayoutParams parametros(int larguraDp) {
        LinearLayout.LayoutParams parametros = new LinearLayout.LayoutParams(
                Dimensoes.dp(contexto, larguraDp), Dimensoes.dp(contexto, ALTURA_CELULA_DP));
        int margem = Dimensoes.dp(contexto, MARGEM_DP);
        parametros.setMargins(margem, margem, margem, margem);
        return parametros;
    }

    private void aplicarStatus(TextView celula, StatusMovimento status) {
        GradientDrawable fundo = (GradientDrawable) ContextCompat.getDrawable(contexto, R.drawable.cell_border).mutate();
        fundo.setColor(Paleta.corDoStatus(status));
        celula.setBackground(fundo);
        celula.setText(status.getRotulo());
    }

    private static String textoDaDificuldade(Movimento movimento) {
        return String.format(java.util.Locale.getDefault(), "⭐ %.2f", movimento.getMediaDificuldade());
    }

    private static String chave(String idDaPessoa, String nomeDoMovimento) {
        return idDaPessoa + SEPARADOR + nomeDoMovimento;
    }
}
