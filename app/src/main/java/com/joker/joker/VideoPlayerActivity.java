package com.joker.joker;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.VideoView;
import androidx.appcompat.app.AppCompatActivity;

public class VideoPlayerActivity extends AppCompatActivity {

    private ImageButton backButton;
    private ImageButton fullscreenButton;
    private TextView videoTitle;
    private TextView videoArtist;
    private VideoView videoView;
    private MediaItem currentVideo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_player);

        // Initialize views using findViewById
        backButton = findViewById(R.id.back_button);
        fullscreenButton = findViewById(R.id.fullscreen_button);
        videoTitle = findViewById(R.id.video_title);
        videoArtist = findViewById(R.id.video_artist);
        videoView = findViewById(R.id.video_view);

        currentVideo = getIntent().getParcelableExtra("video_item");
        setupUI();
        setupVideoPlayer();
        setupControls();
    }

    private void setupUI() {
        if (currentVideo != null) {
            videoTitle.setText(currentVideo.getTitle());
            if (currentVideo.getArtist() != null) {
                videoArtist.setText(currentVideo.getArtist());
            } else {
                videoArtist.setVisibility(View.GONE);
            }
        } else {
            videoTitle.setText("No video selected");
            videoArtist.setVisibility(View.GONE);
        }
    }

    private void setupVideoPlayer() {
        if (currentVideo != null && currentVideo.getPath() != null) {
            try {
                String videoPath = currentVideo.getPath();
                android.util.Log.d("VideoPlayer", "Playing video: " + currentVideo.getTitle() + " | Path: " + videoPath);

                Uri videoUri;
                if (videoPath.startsWith("content://")) {
                    videoUri = Uri.parse(videoPath);
                } else {
                    videoUri = Uri.parse(videoPath);
                }

                // Set up media controller
                MediaController mediaController = new MediaController(this);
                mediaController.setAnchorView(videoView);
                videoView.setMediaController(mediaController);

                // Set video URI and start
                videoView.setVideoURI(videoUri);
                videoView.requestFocus();

                videoView.setOnPreparedListener(mp -> {
                    android.util.Log.d("VideoPlayer", "Video prepared, starting playback");
                    videoView.start();
                });

                videoView.setOnErrorListener((mp, what, extra) -> {
                    android.util.Log.e("VideoPlayer", "Video playback error: " + what + ", " + extra);
                    videoTitle.setText("Error playing video: " + what);
                    return true;
                });

            } catch (Exception e) {
                android.util.Log.e("VideoPlayer", "Error setting up video player: " + e.getMessage());
                videoTitle.setText("Error: " + e.getMessage());
            }
        } else {
            videoTitle.setText("No video file available");
        }
    }

    private void setupControls() {
        backButton.setOnClickListener(v -> onBackPressed());

        fullscreenButton.setOnClickListener(v -> toggleFullscreen());
    }

    private void toggleFullscreen() {
        // Simple fullscreen toggle implementation
        if (isFullscreen()) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_VISIBLE);
            if (getSupportActionBar() != null) {
                getSupportActionBar().show();
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN |
                            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
            if (getSupportActionBar() != null) {
                getSupportActionBar().hide();
            }
        }
    }

    private boolean isFullscreen() {
        return (getWindow().getDecorView().getSystemUiVisibility() &
                View.SYSTEM_UI_FLAG_FULLSCREEN) != 0;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (videoView != null) {
            videoView.stopPlayback();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (videoView != null) {
            videoView.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (videoView != null && !videoView.isPlaying()) {
            videoView.start();
        }
    }
}