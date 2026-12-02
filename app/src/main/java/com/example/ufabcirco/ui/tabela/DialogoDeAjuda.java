package com.example.ufabcirco.ui.tabela;

import android.content.Context;
import android.graphics.Typeface;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.res.ResourcesCompat;

import com.example.ufabcirco.R;
import com.example.ufabcirco.model.StatusMovimento;
import com.example.ufabcirco.model.TipoMovimento;
import com.example.ufabcirco.ui.comum.Dimensoes;
import com.example.ufabcirco.ui.comum.Paleta;

final class DialogoDeAjuda {
    private static final int COR_DO_JA_FEZ_NA_AJUDA = 0xFFFFD700;

    private DialogoDeAjuda() {
    }

    static void mostrar(Context contexto) {
        TextView titulo = new TextView(contexto);
        titulo.setText(R.string.titulo_ajuda);
        titulo.setGravity(Gravity.CENTER);
        titulo.setPadding(0, Dimensoes.dp(contexto, 34), 0, Dimensoes.dp(contexto, 8));
        titulo.setTextColor(Paleta.PRETO);
        titulo.setTextSize(28);
        titulo.setTypeface(ResourcesCompat.getFont(contexto, R.font.pacifico));

        TextView mensagem = new TextView(contexto);
        mensagem.setTypeface(ResourcesCompat.getFont(contexto, R.font.quicksand));
        mensagem.setTextSize(16);
        mensagem.setTextColor(Paleta.TEXTO_DE_AJUDA);
        mensagem.setLineSpacing(0, 1.2f);
        mensagem.setText(montarTexto(contexto));

        LinearLayout recipiente = new LinearLayout(contexto);
        recipiente.setOrientation(LinearLayout.VERTICAL);
        recipiente.setPadding(Dimensoes.dp(contexto, 72), Dimensoes.dp(contexto, 36),
                Dimensoes.dp(contexto, 44), Dimensoes.dp(contexto, 150));
        recipiente.addView(mensagem);

        ScrollView rolagem = new ScrollView(contexto);
        rolagem.addView(recipiente);

        AlertDialog dialogo = new AlertDialog.Builder(contexto)
                .setCustomTitle(titulo)
                .setView(rolagem)
                .create();
        if (dialogo.getWindow() != null) {
            dialogo.getWindow().setBackgroundDrawableResource(R.drawable.bg_profile_menu);
        }
        dialogo.show();
    }

    private static CharSequence montarTexto(Context contexto) {
        SpannableStringBuilder texto = new SpannableStringBuilder();
        String[] t = contexto.getResources().getStringArray(R.array.texto_de_ajuda);

        secao(texto, t[0], t[1]);
        secao(texto, t[2], t[3]);

        status(texto, t[4], t[5], Paleta.TEXTO_DE_AJUDA);
        status(texto, t[6], t[7], COR_DO_JA_FEZ_NA_AJUDA);
        status(texto, t[8], t[9], Paleta.corDoStatus(StatusMovimento.APRENDEU));
        status(texto, t[10], t[11], Paleta.corDoStatus(StatusMovimento.NAO_CONSEGUE));

        secao(texto, "", t[12]);

        status(texto, "\n   " + TipoMovimento.QUEDA.getRotulo() + "s, ", "", Paleta.corDoTipoNaLegenda(TipoMovimento.QUEDA));
        status(texto, TipoMovimento.GIRO.getRotulo() + "s, ", "", Paleta.corDoTipoNaLegenda(TipoMovimento.GIRO));
        status(texto, TipoMovimento.FIGURA.getRotulo() + "s, ", "", Paleta.corDoTipoNaLegenda(TipoMovimento.FIGURA));
        status(texto, TipoMovimento.TRAVA.getRotulo() + "s, ", t[13], Paleta.corDoTipoNaLegenda(TipoMovimento.TRAVA));
        status(texto, TipoMovimento.SUBIDA.getRotulo() + "s", "", Paleta.corDoTipoNaLegenda(TipoMovimento.SUBIDA));

        secao(texto, "", t[14]);
        secao(texto, "", t[15]);
        secao(texto, t[16], t[17]);
        return texto;
    }

    private static void secao(SpannableStringBuilder texto, String titulo, String conteudo) {
        int inicio = texto.length();
        texto.append(titulo);
        texto.setSpan(new StyleSpan(Typeface.BOLD), inicio, texto.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        texto.setSpan(new RelativeSizeSpan(1.1f), inicio, texto.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        texto.append(conteudo);
    }

    private static void status(SpannableStringBuilder texto, String rotulo, String descricao, int cor) {
        int inicio = texto.length();
        texto.append(rotulo);
        texto.setSpan(new ForegroundColorSpan(cor), inicio, texto.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        texto.setSpan(new StyleSpan(Typeface.BOLD), inicio, texto.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        texto.append(descricao);
    }
}
