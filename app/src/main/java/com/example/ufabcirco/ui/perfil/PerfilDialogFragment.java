package com.example.ufabcirco.ui.perfil;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ImageSpan;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.example.ufabcirco.R;
import com.example.ufabcirco.model.Movimento;
import com.example.ufabcirco.model.Pessoa;
import com.example.ufabcirco.model.StatusMovimento;
import com.example.ufabcirco.ui.comum.Paleta;
import com.example.ufabcirco.ui.comum.SublinhadoColorido;
import com.example.ufabcirco.viewmodel.CircoViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PerfilDialogFragment extends DialogFragment {
    private static final String TAG = "PerfilDialogFragment";
    private static final String ARGUMENTO_ID_DA_PESSOA = "idDaPessoa";
    private static final float ZOOM_MINIMO = 0.7f;
    private static final float ZOOM_MAXIMO = 1.2f;
    private static final double PROPORCAO_ALTURA_LARGURA = 5.0 / 7.0;
    private static final float ALTURA_DO_SUBLINHADO = 4f;

    private CircoViewModel viewModel;
    private ScaleGestureDetector detectorDeZoom;
    private float zoom = ZOOM_MINIMO;
    private int larguraBase;

    public static void mostrar(FragmentManager gerenciador, String idDaPessoa) {
        PerfilDialogFragment dialogo = new PerfilDialogFragment();
        Bundle argumentos = new Bundle();
        argumentos.putString(ARGUMENTO_ID_DA_PESSOA, idDaPessoa);
        dialogo.setArguments(argumentos);
        dialogo.show(gerenciador, TAG);
    }

    @Override
    public void onCreate(@Nullable Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        viewModel = new ViewModelProvider(requireActivity()).get(CircoViewModel.class);
        detectorDeZoom = new ScaleGestureDetector(requireContext(), new OuvinteDeZoom());
        larguraBase = (int) (getResources().getDisplayMetrics().widthPixels * 0.85);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle estadoSalvo) {
        View raiz = inflater.inflate(R.layout.fragment_profile_menu, container, false);
        raiz.setOnTouchListener((v, evento) -> {
            detectorDeZoom.onTouchEvent(evento);
            return true;
        });
        return raiz;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialogo = getDialog();
        if (dialogo != null && dialogo.getWindow() != null) {
            Window janela = dialogo.getWindow();
            janela.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            janela.setGravity(Gravity.CENTER);
            redimensionar();
        }
    }

    private void redimensionar() {
        if (getDialog() == null || getDialog().getWindow() == null) {
            return;
        }
        int largura = (int) (larguraBase * zoom);
        getDialog().getWindow().setLayout(largura, (int) (largura * PROPORCAO_ALTURA_LARGURA));
    }

    private class OuvinteDeZoom extends ScaleGestureDetector.SimpleOnScaleGestureListener {
        @Override
        public boolean onScale(ScaleGestureDetector detector) {
            zoom = Math.max(ZOOM_MINIMO, Math.min(zoom * detector.getScaleFactor(), ZOOM_MAXIMO));
            redimensionar();
            return true;
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle estadoSalvo) {
        super.onViewCreated(view, estadoSalvo);
        String id = requireArguments().getString(ARGUMENTO_ID_DA_PESSOA, "");
        Optional<Pessoa> pessoa = viewModel.buscarPessoaPorId(id);
        if (!pessoa.isPresent()) {
            dismiss();
            return;
        }
        preencher(view, pessoa.get());
    }

    private void preencher(View view, Pessoa pessoa) {
        TextView textoNome = view.findViewById(R.id.textViewProfileName);
        TextView textoPapel = view.findViewById(R.id.textViewProfileRole);
        TextView colunaUm = view.findViewById(R.id.textViewColumnOne);
        TextView colunaDois = view.findViewById(R.id.textViewColumnTwo);

        textoNome.setText(pessoa.getNome());
        if (viewModel.isInstrutor(pessoa.getNome())) {
            textoPapel.setText(R.string.papel_instrutor);
            textoPapel.setTextColor(Paleta.INSTRUTOR);
        } else {
            textoPapel.setText(R.string.papel_aluno);
        }

        SpannableStringBuilder textoUm = new SpannableStringBuilder();
        SpannableStringBuilder textoDois = new SpannableStringBuilder();
        float tamanhoDoIcone = colunaUm.getTextSize();

        List<Movimento> registrados = movimentosRegistrados(pessoa);
        for (int i = 0; i < registrados.size(); i++) {
            Movimento movimento = registrados.get(i);
            acrescentarMovimento(i % 2 == 0 ? textoUm : textoDois, movimento,
                    pessoa.getStatus(movimento.getNome()), tamanhoDoIcone);
        }
        colunaUm.setText(textoUm);
        colunaDois.setText(textoDois);
    }

    private List<Movimento> movimentosRegistrados(Pessoa pessoa) {
        List<Movimento> registrados = new ArrayList<>();
        for (Map.Entry<String, StatusMovimento> entrada : pessoa.getStatusRegistrados().entrySet()) {
            Optional<Movimento> movimento = viewModel.buscarMovimentoPorNome(entrada.getKey());
            if (movimento.isPresent() && entrada.getValue().isRegistrado()) {
                registrados.add(movimento.get());
            }
        }
        Collections.sort(registrados, Comparator.comparing(Movimento::getNome));
        return registrados;
    }

    private void acrescentarMovimento(SpannableStringBuilder texto, Movimento movimento,
                                      StatusMovimento status, float tamanhoDoIcone) {
        int inicio = texto.length();
        texto.append(" ");
        int idDoIcone = Paleta.iconeDoStatus(status);
        Drawable icone = idDoIcone != 0 ? ContextCompat.getDrawable(requireContext(), idDoIcone) : null;
        if (icone != null) {
            icone.setBounds(0, 0, (int) tamanhoDoIcone, (int) tamanhoDoIcone);
            texto.setSpan(new ImageSpan(icone, ImageSpan.ALIGN_BASELINE), inicio, texto.length(),
                    Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        } else {
            texto.replace(inicio, texto.length(), "•");
        }

        inicio = texto.length();
        texto.append(" ").append(movimento.getNome()).append("\n");
        texto.setSpan(new SublinhadoColorido(Paleta.corDoTipoNaLegenda(movimento.getTipo()), ALTURA_DO_SUBLINHADO),
                inicio, texto.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
    }
}
