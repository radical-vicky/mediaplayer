package com.joker.joker;

import android.Manifest;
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
import com.joker.joker.databinding.FragmentVideosBinding;
import java.util.ArrayList;
import java.util.List;

public class VideosFragment extends Fragment {

    private FragmentVideosBinding binding;
    private List<MediaItem> videoItems = new ArrayList<>();
    private MusicAdapter videoAdapter;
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
        binding = FragmentVideosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        emptyState = binding.getRoot().findViewById(R.id.empty_state);
        setupRecyclerView();
        checkPermissionsAndLoadVideos();
    }

    private void setupRecyclerView() {
        videoAdapter = new MusicAdapter(videoItems, mediaItem -> {
            if (mediaItem.isVideo()) {
                // Launch VideoPlayerActivity when a video is clicked
                MainActivity activity = (MainActivity) getActivity();
                if (activity != null) {
                    // You can implement video playback here
                    Toast.makeText(getContext(), "Playing video: " + mediaItem.getTitle(), Toast.LENGTH_SHORT).show();
                }
            }
        });

        binding.videosRecyclerView.setAdapter(videoAdapter);
        binding.videosRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    private void checkPermissionsAndLoadVideos() {
        if (hasPermissions()) {
            loadVideos();
        } else {
            showPermissionMessage();
            MainActivity activity = (MainActivity) getActivity();
            if (activity != null) {
                activity.requestPermissions();
            }
        }
    }

    private void loadVideos() {
        if (emptyState != null) {
            emptyState.setText("Loading videos...");
            emptyState.setVisibility(View.VISIBLE);
        }

        new Thread(() -> {
            List<MediaItem> videoFiles = mediaScanner.getVideoFiles();

            requireActivity().runOnUiThread(() -> {
                videoItems.clear();
                videoItems.addAll(videoFiles);
                videoAdapter.notifyDataSetChanged();

                if (videoItems.isEmpty()) {
                    if (hasPermissions()) {
                        showNoVideosMessage();
                    } else {
                        showPermissionMessage();
                    }
                } else {
                    hideEmptyState();
                }
            });
        }).start();
    }

    private boolean hasPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED;
        } else {
            return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }
    }

    private void showPermissionMessage() {
        if (emptyState != null) {
            emptyState.setText("Permissions required to access your videos");
            emptyState.setVisibility(View.VISIBLE);
        }
    }

    private void showNoVideosMessage() {
        if (emptyState != null) {
            emptyState.setText("No videos found on your device");
            emptyState.setVisibility(View.VISIBLE);
        }
    }

    private void hideEmptyState() {
        if (emptyState != null) {
            emptyState.setVisibility(View.GONE);
        }
    }

    public void refreshVideos() {
        if (hasPermissions()) {
            loadVideos();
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