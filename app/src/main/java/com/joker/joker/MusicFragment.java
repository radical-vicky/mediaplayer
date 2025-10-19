package com.joker.joker;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.joker.joker.databinding.FragmentMusicBinding;
import java.util.ArrayList;
import java.util.List;

public class MusicFragment extends Fragment {

    private FragmentMusicBinding binding;
    private List<MediaItem> mediaItems = new ArrayList<>();
    private MusicAdapter musicAdapter;
    private MediaScanner mediaScanner;
    private TextView emptyState;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mediaScanner = new MediaScanner(requireContext());
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentMusicBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize emptyState
        emptyState = binding.getRoot().findViewById(R.id.empty_state);

        setupRecyclerView();
        checkPermissionsAndLoadMusic();
    }

    private void setupRecyclerView() {
        musicAdapter = new MusicAdapter(mediaItems, new MusicAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(MediaItem mediaItem) {
                playSelectedSong(mediaItem);
            }
        });

        binding.musicRecyclerView.setAdapter(musicAdapter);
        binding.musicRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    private void playSelectedSong(MediaItem mediaItem) {
        // Start MediaPlayerService if not already started
        Intent serviceIntent = new Intent(getActivity(), MediaPlayerService.class);
        getActivity().startService(serviceIntent);

        // Give service a moment to start
        new android.os.Handler().postDelayed(() -> {
            MediaPlayerService mediaPlayerService = MediaPlayerService.getInstance();
            if (mediaPlayerService != null) {
                // Set all songs as playlist
                mediaPlayerService.setMediaItems(new ArrayList<>(mediaItems));
                // Play the selected song
                mediaPlayerService.playMedia(mediaItem);

                // Switch to player screen
                MainActivity activity = (MainActivity) getActivity();
                if (activity != null) {
                    activity.showPlayerFragment();
                }

                Toast.makeText(getContext(), "Now playing: " + mediaItem.getTitle(), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Media service not ready", Toast.LENGTH_SHORT).show();
            }
        }, 500);
    }

    private void checkPermissionsAndLoadMusic() {
        if (hasPermissions()) {
            loadMusic();
        } else {
            showPermissionMessage();
            MainActivity activity = (MainActivity) getActivity();
            if (activity != null) {
                activity.requestPermissions();
            }
        }
    }

    private void loadMusic() {
        if (emptyState != null) {
            emptyState.setText("Loading music...");
            emptyState.setVisibility(View.VISIBLE);
        }

        new Thread(() -> {
            List<MediaItem> audioFiles = mediaScanner.getAudioFiles();

            requireActivity().runOnUiThread(() -> {
                mediaItems.clear();
                mediaItems.addAll(audioFiles);
                musicAdapter.notifyDataSetChanged();

                if (mediaItems.isEmpty()) {
                    if (hasPermissions()) {
                        showNoMusicMessage();
                    } else {
                        showPermissionMessage();
                    }
                } else {
                    hideEmptyState();
                    Toast.makeText(getContext(), "Loaded " + mediaItems.size() + " songs", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    private boolean hasPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED;
        } else {
            return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }
    }

    private void showPermissionMessage() {
        if (emptyState != null) {
            emptyState.setText("Permissions required to access your music");
            emptyState.setVisibility(View.VISIBLE);
        }
    }

    private void showNoMusicMessage() {
        if (emptyState != null) {
            emptyState.setText("No music found on your device");
            emptyState.setVisibility(View.VISIBLE);
        }
    }

    private void hideEmptyState() {
        if (emptyState != null) {
            emptyState.setVisibility(View.GONE);
        }
    }

    public void refreshMusic() {
        if (hasPermissions()) {
            loadMusic();
        } else {
            showPermissionMessage();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}