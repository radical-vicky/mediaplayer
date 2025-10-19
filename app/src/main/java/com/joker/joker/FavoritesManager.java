package com.joker.joker;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FavoritesManager {
    private static FavoritesManager instance;
    private SharedPreferences preferences;
    private Set<String> favoriteIds;

    private static final String FAVORITES_KEY = "favorite_media_ids";

    private FavoritesManager(Context context) {
        preferences = context.getSharedPreferences("favorites", Context.MODE_PRIVATE);
        favoriteIds = preferences.getStringSet(FAVORITES_KEY, new HashSet<>());
    }

    public static synchronized FavoritesManager getInstance(Context context) {
        if (instance == null) {
            instance = new FavoritesManager(context);
        }
        return instance;
    }

    public void addToFavorites(MediaItem mediaItem) {
        favoriteIds.add(String.valueOf(mediaItem.getId()));
        saveFavorites();
    }

    public void removeFromFavorites(MediaItem mediaItem) {
        favoriteIds.remove(String.valueOf(mediaItem.getId()));
        saveFavorites();
    }

    public boolean isFavorite(MediaItem mediaItem) {
        return favoriteIds.contains(String.valueOf(mediaItem.getId()));
    }

    public List<MediaItem> getFavorites(List<MediaItem> allMedia) {
        List<MediaItem> favorites = new ArrayList<>();
        for (MediaItem item : allMedia) {
            if (isFavorite(item)) {
                favorites.add(item);
            }
        }
        return favorites;
    }

    private void saveFavorites() {
        preferences.edit().putStringSet(FAVORITES_KEY, favoriteIds).apply();
    }
}