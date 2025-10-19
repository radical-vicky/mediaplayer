package com.joker.joker;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.joker.joker.databinding.FragmentPlayerBinding;

public class PlayerFragment extends Fragment {

    private FragmentPlayerBinding binding;
    private MediaItem currentMedia;

    private BroadcastReceiver playbackReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("MEDIA_PLAYBACK_STATE_CHANGED".equals(intent.getAction())) {
                boolean isPlaying = intent.getBooleanExtra("is_playing", false);
                updatePlayPauseButton(isPlaying);

                MediaItem mediaItem = intent.getParcelableExtra("current_media");
                if (mediaItem != null) {
                    updatePlayerUI(mediaItem);
                }
            } else if ("MEDIA_PLAYBACK_ERROR".equals(intent.getAction())) {
                String error = intent.getStringExtra("error_message");
                Toast.makeText(getContext(), "Playback error: " + error, Toast.LENGTH_LONG).show();
            }
        }
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPlayerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupPlayerUI();
        setupControls();
        registerReceivers();
    }

    private void setupPlayerUI() {
        // Get current playing media from service
        MediaPlayerService service = MediaPlayerService.getInstance();
        if (service != null) {
            currentMedia = MediaPlayerService.getCurrentMediaItem();
        }

        if (currentMedia != null) {
            updatePlayerUI(currentMedia);
        } else {
            binding.songTitle.setText("No media playing");
            binding.songArtist.setText("Select a song to play");
        }

        // Update play/pause button based on current state
        boolean isPlaying = MediaPlayerService.isPlaying();
        updatePlayPauseButton(isPlaying);
    }

    private void updatePlayerUI(MediaItem mediaItem) {
        binding.songTitle.setText(mediaItem.getTitle());
        binding.songArtist.setText(mediaItem.getArtist() != null ? mediaItem.getArtist() : "Unknown Artist");

        // You can also load album art here if available
        currentMedia = mediaItem;
    }

    private void updatePlayPauseButton(boolean isPlaying) {
        binding.playPauseButton.setImageResource(
                isPlaying ? R.drawable.ic_pause : R.drawable.ic_play
        );
    }

    private void setupControls() {
        binding.playPauseButton.setOnClickListener(v -> togglePlayPause());
        binding.nextButton.setOnClickListener(v -> playNext());
        binding.previousButton.setOnClickListener(v -> playPrevious());

        setupSeekBar();
    }

    private void togglePlayPause() {
        MediaPlayerService service = MediaPlayerService.getInstance();
        if (service != null) {
            if (MediaPlayerService.isPlaying()) {
                service.pause();
            } else {
                service.play();
            }
        }
    }

    private void playNext() {
        MediaPlayerService service = MediaPlayerService.getInstance();
        if (service != null) {
            service.playNext();
        }
    }

    private void playPrevious() {
        MediaPlayerService service = MediaPlayerService.getInstance();
        if (service != null) {
            service.playPrevious();
        }
    }

    private void setupSeekBar() {
        binding.seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // You can implement seek functionality here
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void registerReceivers() {
        IntentFilter filter = new IntentFilter();
        filter.addAction("MEDIA_PLAYBACK_STATE_CHANGED");
        filter.addAction("MEDIA_PLAYBACK_ERROR");
        requireActivity().registerReceiver(playbackReceiver, filter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (requireActivity() != null) {
            requireActivity().unregisterReceiver(playbackReceiver);
        }
        binding = null;
    }
}