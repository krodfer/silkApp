package com.example.ufabcirco.ui.galeria;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ufabcirco.R;
import com.example.ufabcirco.model.Postagem;
import com.example.ufabcirco.ui.comum.PosicaoCircular;
import com.example.ufabcirco.ui.video.FullscreenVideoActivity;

import java.util.ArrayList;
import java.util.List;

public class GaleriaAdapter extends RecyclerView.Adapter<GaleriaAdapter.PostagemViewHolder> {
    private static final int NENHUMA = -1;

    private final List<Postagem> postagens = new ArrayList<>();
    private int posicaoTocando = NENHUMA;

    public void setPostagens(List<Postagem> novas) {
        postagens.clear();
        postagens.addAll(novas);
        posicaoTocando = NENHUMA;
        notifyDataSetChanged();
    }

    public int getQuantidade() {
        return postagens.size();
    }

    public Postagem getPostagemNaPosicao(int posicaoVirtual) {
        if (postagens.isEmpty() || posicaoVirtual < 0) {
            return null;
        }
        return postagens.get(PosicaoCircular.indiceReal(posicaoVirtual, postagens.size()));
    }

    public void definirPosicaoTocando(int novaPosicao) {
        if (posicaoTocando == novaPosicao) {
            return;
        }
        int anterior = posicaoTocando;
        posicaoTocando = novaPosicao;
        if (anterior != NENHUMA) {
            notifyItemChanged(anterior);
        }
        if (novaPosicao != NENHUMA) {
            notifyItemChanged(novaPosicao);
        }
    }

    @NonNull
    @Override
    public PostagemViewHolder onCreateViewHolder(@NonNull ViewGroup pai, int tipo) {
        View item = LayoutInflater.from(pai.getContext()).inflate(R.layout.item_galeria_post, pai, false);
        return new PostagemViewHolder(item);
    }

    @Override
    public void onBindViewHolder(@NonNull PostagemViewHolder holder, int posicao) {
        Postagem postagem = getPostagemNaPosicao(posicao);
        if (postagem == null) {
            return;
        }
        holder.vincular(postagem);
        if (posicao == posicaoTocando) {
            holder.tocar();
        } else {
            holder.pausar();
        }
    }

    @Override
    public int getItemCount() {
        return PosicaoCircular.contagemVirtual(postagens.size());
    }

    @Override
    public void onViewDetachedFromWindow(@NonNull PostagemViewHolder holder) {
        super.onViewDetachedFromWindow(holder);
        holder.pausar();
    }

    @Override
    public void onViewRecycled(@NonNull PostagemViewHolder holder) {
        super.onViewRecycled(holder);
        holder.liberar();
    }

    static class PostagemViewHolder extends RecyclerView.ViewHolder {
        private final VideoView video;

        PostagemViewHolder(@NonNull View itemView) {
            super(itemView);
            video = itemView.findViewById(R.id.videoViewPost);
        }

        void vincular(Postagem postagem) {
            String url = postagem.getUrl();
            if (url == null || url.isEmpty()) {
                video.setVisibility(View.GONE);
                return;
            }
            video.setVisibility(View.VISIBLE);
            video.setVideoURI(Uri.parse(url));
            video.setOnPreparedListener(player -> player.setLooping(true));
            video.setOnClickListener(v -> abrirEmTelaCheia(url));
        }

        private void abrirEmTelaCheia(String url) {
            Context contexto = itemView.getContext();
            Intent intencao = new Intent(contexto, FullscreenVideoActivity.class);
            intencao.putExtra(FullscreenVideoActivity.EXTRA_URL_DO_VIDEO, url);
            contexto.startActivity(intencao);
        }

        void tocar() {
            if (!video.isPlaying()) {
                video.start();
            }
        }

        void pausar() {
            if (video.isPlaying()) {
                video.pause();
            }
        }

        void liberar() {
            video.stopPlayback();
        }
    }
}
