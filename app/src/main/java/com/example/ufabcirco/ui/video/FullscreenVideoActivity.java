package com.example.ufabcirco.ui.video;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.MediaController;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.example.ufabcirco.R;

public class FullscreenVideoActivity extends AppCompatActivity {
    public static final String EXTRA_URL_DO_VIDEO = "video_url";

    private VideoView video;
    private MediaController controles;

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        setContentView(R.layout.activity_fullscreen_video);
        esconderBarrasDoSistema();

        String url = getIntent().getStringExtra(EXTRA_URL_DO_VIDEO);
        if (url == null) {
            finish();
            return;
        }

        video = findViewById(R.id.fullscreenVideoView);
        controles = new MediaController(this);
        controles.setAnchorView(video);
        controles.setVisibility(View.GONE);
        video.setMediaController(controles);
        video.setVideoURI(Uri.parse(url));
        video.setOnPreparedListener(player -> {
            video.start();
            controles.setVisibility(View.VISIBLE);
        });
        video.setOnClickListener(v -> {
            if (controles.isShowing()) {
                controles.hide();
            } else {
                controles.show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        esconderBarrasDoSistema();
    }

    @Override
    protected void onDestroy() {
        if (video != null) {
            video.stopPlayback();
        }
        super.onDestroy();
    }

    private void esconderBarrasDoSistema() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controlador =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controlador.hide(WindowInsetsCompat.Type.systemBars());
        controlador.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
    }
}
