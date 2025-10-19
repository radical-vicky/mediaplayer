package com.joker.joker;

import android.graphics.Color;
import android.graphics.PorterDuff;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.joker.joker.databinding.ItemMusicBinding;
import java.util.List;

public class MusicAdapter extends RecyclerView.Adapter<MusicAdapter.MusicViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(MediaItem mediaItem);
    }

    private List<MediaItem> mediaItems;
    private OnItemClickListener listener;

    public MusicAdapter(List<MediaItem> mediaItems, OnItemClickListener listener) {
        this.mediaItems = mediaItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MusicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMusicBinding binding = ItemMusicBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MusicViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MusicViewHolder holder, int position) {
        holder.bind(mediaItems.get(position));
    }

    @Override
    public int getItemCount() {
        return mediaItems.size();
    }

    public void updateMediaItems(List<MediaItem> newMediaItems) {
        this.mediaItems.clear();
        this.mediaItems.addAll(newMediaItems);
        notifyDataSetChanged();
    }

    class MusicViewHolder extends RecyclerView.ViewHolder {
        private ItemMusicBinding binding;
        private FavoritesManager favoritesManager;
        private ImageButton favoriteButton;

        MusicViewHolder(ItemMusicBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.favoritesManager = FavoritesManager.getInstance(binding.getRoot().getContext());
            this.favoriteButton = binding.getRoot().findViewById(R.id.favorite_button);
        }

        void bind(MediaItem mediaItem) {
            binding.songTitle.setText(mediaItem.getTitle());
            binding.songArtist.setText(mediaItem.getArtist() != null ?
                    mediaItem.getArtist() : "Unknown Artist");

            String duration = formatDuration(mediaItem.getDuration());
            binding.songDuration.setText(duration);

            // Update favorite button
            updateFavoriteButton(mediaItem);

            // Set click listener for favorite button
            if (favoriteButton != null) {
                favoriteButton.setOnClickListener(v -> toggleFavorite(mediaItem));
            }

            // Set click listener for the entire item
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(mediaItem);
                }
            });

            // Load thumbnail if available
            if (mediaItem.getThumbnail() != null) {
                Glide.with(binding.getRoot().getContext())
                        .load(mediaItem.getThumbnail())
                        .placeholder(R.drawable.ic_music_note)
                        .into(binding.songThumbnail);
            } else {
                binding.songThumbnail.setImageResource(R.drawable.ic_music_note);
            }
        }

        private void updateFavoriteButton(MediaItem mediaItem) {
            if (favoriteButton != null) {
                boolean isFavorite = favoritesManager.isFavorite(mediaItem);
                favoriteButton.setImageResource(
                        isFavorite ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border
                );
                favoriteButton.setColorFilter(
                        isFavorite ? Color.RED : Color.WHITE,
                        PorterDuff.Mode.SRC_IN
                );
            }
        }

        private void toggleFavorite(MediaItem mediaItem) {
            if (favoritesManager.isFavorite(mediaItem)) {
                favoritesManager.removeFromFavorites(mediaItem);
            } else {
                favoritesManager.addToFavorites(mediaItem);
            }
            updateFavoriteButton(mediaItem);

            Toast.makeText(binding.getRoot().getContext(),
                    favoritesManager.isFavorite(mediaItem) ? "Added to favorites" : "Removed from favorites",
                    Toast.LENGTH_SHORT).show();
        }

        private String formatDuration(long duration) {
            long minutes = duration / 60000;
            long seconds = (duration % 60000) / 1000;
            return String.format("%02d:%02d", minutes, seconds);
        }
    }
}