package com.joker.joker;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;

public class PlaylistManager {
    private static PlaylistManager instance;
    private List<Playlist> playlists;
    private SharedPreferences preferences;

    private PlaylistManager(Context context) {
        playlists = new ArrayList<>();
        preferences = context.getSharedPreferences("playlists", Context.MODE_PRIVATE);
        loadPlaylists();
    }

    public static synchronized PlaylistManager getInstance(Context context) {
        if (instance == null) {
            instance = new PlaylistManager(context);
        }
        return instance;
    }

    public void createPlaylist(String name) {
        Playlist playlist = new Playlist(name);
        playlist.setId(System.currentTimeMillis());
        playlists.add(playlist);
        savePlaylists();
    }

    public void deletePlaylist(Playlist playlist) {
        playlists.remove(playlist);
        savePlaylists();
    }

    public void addToPlaylist(Playlist playlist, MediaItem mediaItem) {
        playlist.addMediaItem(mediaItem);
        savePlaylists();
    }

    public void removeFromPlaylist(Playlist playlist, MediaItem mediaItem) {
        playlist.removeMediaItem(mediaItem);
        savePlaylists();
    }

    private void savePlaylists() {
        // Simple implementation - in real app, use database or proper serialization
        SharedPreferences.Editor editor = preferences.edit();
        editor.putInt("playlist_count", playlists.size());
        for (int i = 0; i < playlists.size(); i++) {
            editor.putString("playlist_" + i, playlists.get(i).getName());
        }
        editor.apply();
    }

    private void loadPlaylists() {
        // Simple implementation
        int count = preferences.getInt("playlist_count", 0);
        for (int i = 0; i < count; i++) {
            String name = preferences.getString("playlist_" + i, "");
            if (!name.isEmpty()) {
                playlists.add(new Playlist(name));
            }
        }

        // Create default playlists if none exist
        if (playlists.isEmpty()) {
            createPlaylist("Favorites");
            createPlaylist("Recently Played");
        }
    }

    public List<Playlist> getPlaylists() {
        return new ArrayList<>(playlists);
    }

    public Playlist getPlaylistById(long id) {
        for (Playlist playlist : playlists) {
            if (playlist.getId() == id) {
                return playlist;
            }
        }
        return null;
    }
}