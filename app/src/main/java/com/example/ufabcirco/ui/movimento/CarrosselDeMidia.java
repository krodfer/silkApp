package com.example.ufabcirco.ui.movimento;

import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.example.ufabcirco.R;
import com.example.ufabcirco.model.Movimento;
import com.example.ufabcirco.ui.comum.Dimensoes;
import com.example.ufabcirco.ui.comum.Paleta;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.ui.PlayerView;

import java.util.ArrayList;
import java.util.List;

final class CarrosselDeMidia {
    private final Fragment dono;
    private final Movimento movimento;
    private final ImageView imagem;
    private final PlayerView video;
    private final TextView contador;
    private final ProgressBar carregando;
    private final List<String> midias = new ArrayList<>();

    private int indiceAtual = 0;
    private ExoPlayer player;

    CarrosselDeMidia(Fragment dono, View raiz, Movimento movimento) {
        this.dono = dono;
        this.movimento = movimento;
        this.imagem = raiz.findViewById(R.id.imageViewDetail);
        this.video = raiz.findViewById(R.id.videoViewDetail);
        this.contador = raiz.findViewById(R.id.textViewImageCounter);
        this.carregando = raiz.findViewById(R.id.progressBarLoading);
        midias.addAll(movimento.getFotos());
        midias.addAll(movimento.getVideos());
    }

    void iniciar() {
        GradientDrawable fundo = new GradientDrawable();
        fundo.setShape(GradientDrawable.RECTANGLE);
        fundo.setCornerRadius(Dimensoes.dp(dono.requireContext(), 18));
        fundo.setColor(Paleta.ROXO_TRANSLUCIDO);
        contador.setBackground(fundo);

        if (midias.isEmpty()) {
            carregando.setVisibility(View.GONE);
            contador.setVisibility(View.GONE);
            return;
        }

        exibirAtual();
        imagem.setOnClickListener(v -> avancar());
        video.setOnTouchListener((v, evento) -> {
            if (evento.getAction() == MotionEvent.ACTION_UP) {
                avancar();
            }
            return true;
        });
    }

    void pausar() {
        if (player != null) {
            player.pause();
        }
    }

    void liberar() {
        if (player != null) {
            player.release();
            player = null;
        }
    }

    private void avancar() {
        indiceAtual = (indiceAtual + 1) % midias.size();
        exibirAtual();
    }

    private void exibirAtual() {
        carregando.setVisibility(View.VISIBLE);
        contador.setVisibility(View.VISIBLE);
        contador.setText(dono.getString(R.string.contador_de_midia, indiceAtual + 1, midias.size()));

        String url = midias.get(indiceAtual);
        if (movimento.isVideo(url)) {
            exibirVideo(url);
        } else {
            exibirImagem(url);
        }
    }

    private void exibirVideo(String url) {
        imagem.setVisibility(View.GONE);
        video.setVisibility(View.VISIBLE);
        if (player == null) {
            player = new ExoPlayer.Builder(dono.requireContext()).build();
            video.setPlayer(player);
            player.setRepeatMode(Player.REPEAT_MODE_ALL);
            player.addListener(new Player.Listener() {
                @Override
                public void onPlaybackStateChanged(int estado) {
                    if (estado == Player.STATE_READY) {
                        carregando.setVisibility(View.GONE);
                    }
                }
            });
        }
        player.setMediaItem(MediaItem.fromUri(url));
        player.prepare();
        player.play();
    }

    private void exibirImagem(String url) {
        if (player != null) {
            player.stop();
        }
        video.setVisibility(View.GONE);
        imagem.setVisibility(View.VISIBLE);
        Glide.with(dono).load(url).listener(new RequestListener<Drawable>() {
            @Override
            public boolean onLoadFailed(@Nullable GlideException erro, Object modelo,
                                        Target<Drawable> alvo, boolean primeiroRecurso) {
                carregando.setVisibility(View.GONE);
                return false;
            }

            @Override
            public boolean onResourceReady(Drawable recurso, Object modelo, Target<Drawable> alvo,
                                           DataSource origem, boolean primeiroRecurso) {
                carregando.setVisibility(View.GONE);
                return false;
            }
        }).into(imagem);
    }
}
