package com.example.ufabcirco.ui.movimento;

import android.content.Context;
import android.graphics.Typeface;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;

import com.example.ufabcirco.R;
import com.example.ufabcirco.model.DescricaoMovimento;
import com.example.ufabcirco.model.TextoComReferencias;
import com.example.ufabcirco.ui.comum.Dimensoes;
import com.example.ufabcirco.ui.comum.Paleta;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

final class SecoesDaDescricao {
    private final Context contexto;
    private final LinearLayout recipienteDosBotoes;
    private final TextView textoDaSecao;
    private final Consumer<String> aoAbrirMovimento;
    private final List<Button> botoes = new ArrayList<>();

    SecoesDaDescricao(View raiz, Consumer<String> aoAbrirMovimento) {
        this.contexto = raiz.getContext();
        this.recipienteDosBotoes = raiz.findViewById(R.id.sectionButtonsContainer);
        this.textoDaSecao = raiz.findViewById(R.id.textViewContent);
        this.aoAbrirMovimento = aoAbrirMovimento;
    }

    void exibir(DescricaoMovimento descricao) {
        Typeface fonte = ResourcesCompat.getFont(contexto, R.font.quicksand);
        for (DescricaoMovimento.Secao secao : descricao.getSecoes()) {
            Button botao = criarBotao(secao, fonte);
            botoes.add(botao);
            recipienteDosBotoes.addView(botao);
        }
        if (!descricao.getSecoes().isEmpty()) {
            selecionar(descricao.getSecoes().get(0), botoes.get(0));
        }
    }

    private Button criarBotao(DescricaoMovimento.Secao secao, Typeface fonte) {
        Button botao = new Button(contexto);
        botao.setText(secao.getTitulo());
        botao.setBackgroundResource(R.drawable.bg_button_layout);
        botao.setTextColor(Paleta.ROXO);
        botao.setTypeface(fonte, Typeface.BOLD);
        botao.setAllCaps(false);

        LinearLayout.LayoutParams parametros =
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        parametros.setMargins(Dimensoes.dp(contexto, 4), Dimensoes.dp(contexto, 36),
                Dimensoes.dp(contexto, 8), Dimensoes.dp(contexto, 15));
        botao.setLayoutParams(parametros);
        botao.setOnClickListener(v -> selecionar(secao, botao));
        return botao;
    }

    private void selecionar(DescricaoMovimento.Secao secao, Button selecionado) {
        for (Button botao : botoes) {
            botao.setBackgroundResource(R.drawable.bg_button_layout);
        }
        selecionado.setBackgroundResource(R.drawable.bg_button_inverted);

        SpannableStringBuilder texto = new SpannableStringBuilder();
        int numero = 1;
        for (String linha : secao.getLinhas()) {
            String prefixo = numero + ") ";
            SpannableStringBuilder linhaFormatada = formatarLinha(linha);
            linhaFormatada.insert(0, prefixo);
            linhaFormatada.setSpan(new ForegroundColorSpan(Paleta.ROXO), 0, prefixo.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            texto.append(linhaFormatada).append("\n\n");
            numero++;
        }
        textoDaSecao.setText(texto);
        textoDaSecao.setMovementMethod(LinkMovementMethod.getInstance());
    }

    private SpannableStringBuilder formatarLinha(String linha) {
        TextoComReferencias interpretado = TextoComReferencias.interpretar(linha);
        SpannableStringBuilder formatado = new SpannableStringBuilder(interpretado.getTextoLimpo());
        for (TextoComReferencias.Referencia referencia : interpretado.getReferencias()) {
            String destino = referencia.getNomeMovimento();
            formatado.setSpan(new ClickableSpan() {
                @Override
                public void onClick(@NonNull View widget) {
                    aoAbrirMovimento.accept(destino);
                }

                @Override
                public void updateDrawState(@NonNull TextPaint pincel) {
                    super.updateDrawState(pincel);
                    pincel.setColor(Paleta.ROXO);
                    pincel.setUnderlineText(true);
                    pincel.setFakeBoldText(true);
                }
            }, referencia.getInicio(), referencia.getFim(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return formatado;
    }
}
