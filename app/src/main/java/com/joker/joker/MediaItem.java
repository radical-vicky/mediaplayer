package com.joker.joker;

import android.os.Parcel;
import android.os.Parcelable;

public class MediaItem implements Parcelable {
    private long id;
    private String title;
    private String artist;
    private String album;
    private long duration;
    private String path;
    private String thumbnail;
    private boolean isVideo;
    private long fileSize;
    private String mimeType;
    private boolean fileExists;

    public MediaItem(long id, String title, String artist, String album,
                     long duration, String path, String thumbnail, boolean isVideo) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.duration = duration;
        this.path = path;
        this.thumbnail = thumbnail;
        this.isVideo = isVideo;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist; }

    public String getAlbum() { return album; }
    public void setAlbum(String album) { this.album = album; }

    public long getDuration() { return duration; }
    public void setDuration(long duration) { this.duration = duration; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public String getThumbnail() { return thumbnail; }
    public void setThumbnail(String thumbnail) { this.thumbnail = thumbnail; }

    public boolean isVideo() { return isVideo; }
    public void setVideo(boolean video) { isVideo = video; }

    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }

    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }

    public boolean isFileExists() { return fileExists; }
    public void setFileExists(boolean fileExists) { this.fileExists = fileExists; }

    // Parcelable implementation
    protected MediaItem(Parcel in) {
        id = in.readLong();
        title = in.readString();
        artist = in.readString();
        album = in.readString();
        duration = in.readLong();
        path = in.readString();
        thumbnail = in.readString();
        isVideo = in.readByte() != 0;
        fileSize = in.readLong();
        mimeType = in.readString();
        fileExists = in.readByte() != 0;
    }

    public static final Creator<MediaItem> CREATOR = new Creator<MediaItem>() {
        @Override
        public MediaItem createFromParcel(Parcel in) {
            return new MediaItem(in);
        }

        @Override
        public MediaItem[] newArray(int size) {
            return new MediaItem[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeString(title);
        dest.writeString(artist);
        dest.writeString(album);
        dest.writeLong(duration);
        dest.writeString(path);
        dest.writeString(thumbnail);
        dest.writeByte((byte) (isVideo ? 1 : 0));
        dest.writeLong(fileSize);
        dest.writeString(mimeType);
        dest.writeByte((byte) (fileExists ? 1 : 0));
    }
}