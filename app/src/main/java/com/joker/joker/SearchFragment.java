package com.joker.joker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class SearchFragment extends Fragment {

    private SearchView searchView;
    private RecyclerView searchRecyclerView;
    private TextView emptyState;
    private List<MediaItem> allMediaItems = new ArrayList<>();
    private List<MediaItem> searchResults = new ArrayList<>();
    private MusicAdapter searchAdapter;
    private MediaScanner mediaScanner;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mediaScanner = new MediaScanner(requireContext());
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout without View Binding
        View view = inflater.inflate(R.layout.fragment_search, container, false);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views using findViewById
        searchView = view.findViewById(R.id.search_view);
        searchRecyclerView = view.findViewById(R.id.search_recycler_view);
        emptyState = view.findViewById(R.id.empty_state);

        setupRecyclerView();
        setupSearchView();
        loadAllMedia();
    }

    private void setupRecyclerView() {
        searchAdapter = new MusicAdapter(searchResults, mediaItem -> {
            MediaPlayerService mediaPlayerService = MediaPlayerService.getInstance();
            if (mediaPlayerService != null) {
                mediaPlayerService.setMediaItems(new ArrayList<>(searchResults));
                mediaPlayerService.playMedia(mediaItem);

                MainActivity activity = (MainActivity) getActivity();
                if (activity != null) {
                    activity.showPlayerFragment();
                }
            }
        });

        searchRecyclerView.setAdapter(searchAdapter);
        searchRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.length() >= 2) {
                    performSearch(newText);
                } else {
                    searchResults.clear();
                    searchAdapter.notifyDataSetChanged();
                    emptyState.setVisibility(View.VISIBLE);
                }
                return true;
            }
        });
    }

    private void loadAllMedia() {
        new Thread(() -> {
            List<MediaItem> audioFiles = mediaScanner.getAudioFiles();
            List<MediaItem> videoFiles = mediaScanner.getVideoFiles();

            allMediaItems.clear();
            allMediaItems.addAll(audioFiles);
            allMediaItems.addAll(videoFiles);
        }).start();
    }

    private void performSearch(String query) {
        if (allMediaItems.isEmpty()) {
            return;
        }

        searchResults.clear();

        String lowerCaseQuery = query.toLowerCase();
        for (MediaItem item : allMediaItems) {
            if (item.getTitle().toLowerCase().contains(lowerCaseQuery) ||
                    (item.getArtist() != null && item.getArtist().toLowerCase().contains(lowerCaseQuery)) ||
                    (item.getAlbum() != null && item.getAlbum().toLowerCase().contains(lowerCaseQuery))) {
                searchResults.add(item);
            }
        }

        searchAdapter.notifyDataSetChanged();
        emptyState.setVisibility(searchResults.isEmpty() ? View.VISIBLE : View.GONE);
    }
}