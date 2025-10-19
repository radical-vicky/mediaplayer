package com.joker.joker;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Playlist {
    private long id;
    private String name;
    private List<MediaItem> mediaItems;
    private Date createdDate;

    public Playlist() {
        this.mediaItems = new ArrayList<>();
        this.createdDate = new Date();
    }

    public Playlist(String name) {
        this();
        this.name = name;
    }

    public void addMediaItem(MediaItem mediaItem) {
        mediaItems.add(mediaItem);
    }

    public void removeMediaItem(MediaItem mediaItem) {
        mediaItems.remove(mediaItem);
    }

    public void clear() {
        mediaItems.clear();
    }

    public int getItemCount() {
        return mediaItems.size();
    }

    public long getTotalDuration() {
        long total = 0;
        for (MediaItem item : mediaItems) {
            total += item.getDuration();
        }
        return total;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<MediaItem> getMediaItems() { return mediaItems; }
    public void setMediaItems(List<MediaItem> mediaItems) { this.mediaItems = mediaItems; }

    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }
}