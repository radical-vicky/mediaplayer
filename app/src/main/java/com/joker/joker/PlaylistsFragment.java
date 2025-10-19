package com.joker.joker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class PlaylistsFragment extends Fragment {

    private RecyclerView playlistsRecyclerView;
    private FloatingActionButton addPlaylistFab;
    private PlaylistManager playlistManager;
    private PlaylistAdapter playlistAdapter;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        playlistManager = PlaylistManager.getInstance(requireContext());
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout without View Binding
        View view = inflater.inflate(R.layout.fragment_playlists, container, false);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views using findViewById
        playlistsRecyclerView = view.findViewById(R.id.playlists_recycler_view);
        addPlaylistFab = view.findViewById(R.id.add_playlist_fab);

        setupRecyclerView();
        loadPlaylists();
        setupFAB();
    }

    private void setupRecyclerView() {
        playlistAdapter = new PlaylistAdapter(playlistManager.getPlaylists(), new PlaylistAdapter.OnPlaylistClickListener() {
            @Override
            public void onPlaylistClick(Playlist playlist) {
                openPlaylistDetails(playlist);
            }

            @Override
            public void onPlaylistMenuClick(Playlist playlist, View view) {
                showPlaylistMenu(playlist, view);
            }
        });

        playlistsRecyclerView.setAdapter(playlistAdapter);
        playlistsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    private void loadPlaylists() {
        playlistAdapter.updatePlaylists(playlistManager.getPlaylists());
    }

    private void setupFAB() {
        addPlaylistFab.setOnClickListener(v -> showCreatePlaylistDialog());
    }

    private void showCreatePlaylistDialog() {
        // Your dialog implementation here
    }

    private void openPlaylistDetails(Playlist playlist) {
        // Your implementation here
    }

    private void showPlaylistMenu(Playlist playlist, View view) {
        // Your implementation here
    }
}