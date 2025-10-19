package com.joker.joker;

import android.Manifest;
import android.content.ContentUris;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import androidx.core.content.ContextCompat;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MediaScanner {
    private Context context;

    public MediaScanner(Context context) {
        this.context = context;
    }

    public List<MediaItem> getAudioFiles() {
        List<MediaItem> audioList = new ArrayList<>();

        if (!hasPermissions()) {
            Log.e("MediaScanner", "❌ No permissions to read media files");
            return audioList;
        }

        Log.d("MediaScanner", "🔍 Scanning for audio files...");

        String[] projection = {
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.DATA,
                MediaStore.Audio.Media.SIZE,
                MediaStore.Audio.Media.ALBUM_ID,
                MediaStore.Audio.Media.DISPLAY_NAME,
                MediaStore.Audio.Media.MIME_TYPE
        };

        String selection = MediaStore.Audio.Media.IS_MUSIC + " != 0";

        try (Cursor cursor = context.getContentResolver().query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                null,
                MediaStore.Audio.Media.TITLE + " ASC")) {

            if (cursor != null) {
                Log.d("MediaScanner", "✅ Audio cursor created, count: " + cursor.getCount());

                if (cursor.moveToFirst()) {
                    int idColumn = cursor.getColumnIndex(MediaStore.Audio.Media._ID);
                    int titleColumn = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE);
                    int artistColumn = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST);
                    int albumColumn = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM);
                    int durationColumn = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION);
                    int dataColumn = cursor.getColumnIndex(MediaStore.Audio.Media.DATA);
                    int sizeColumn = cursor.getColumnIndex(MediaStore.Audio.Media.SIZE);
                    int albumIdColumn = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ID);
                    int mimeTypeColumn = cursor.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE);

                    int fileCount = 0;
                    do {
                        try {
                            long id = cursor.getLong(idColumn);
                            String title = cursor.getString(titleColumn);
                            String artist = cursor.getString(artistColumn);
                            String album = cursor.getString(albumColumn);
                            long duration = cursor.getLong(durationColumn);
                            String filePath = cursor.getString(dataColumn);
                            long fileSize = cursor.getLong(sizeColumn);
                            String mimeType = cursor.getString(mimeTypeColumn);

                            if (title == null) title = "Unknown Title";
                            if (artist == null) artist = "Unknown Artist";
                            if (album == null) album = "Unknown Album";

                            // Check if file actually exists
                            boolean fileExists = false;
                            String finalPath = filePath;

                            if (filePath != null) {
                                File file = new File(filePath);
                                fileExists = file.exists();
                                if (!fileExists) {
                                    Log.w("MediaScanner", "⚠️ File doesn't exist: " + filePath);
                                }
                            }

                            // Create both content URI and file path options
                            Uri contentUri = ContentUris.withAppendedId(
                                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id);

                            String thumbnail = getAlbumArt(cursor.getLong(albumIdColumn));

                            // Use file path if it exists, otherwise use content URI
                            String playPath = fileExists ? filePath : contentUri.toString();

                            MediaItem mediaItem = new MediaItem(
                                    id, title, artist, album, duration,
                                    playPath,
                                    thumbnail, false
                            );

                            // Set additional info for debugging
                            mediaItem.setFileSize(fileSize);
                            mediaItem.setMimeType(mimeType);
                            mediaItem.setFileExists(fileExists);

                            Log.d("MediaScanner", "🎵 Found: " + title +
                                    " | Path: " + playPath +
                                    " | Size: " + fileSize +
                                    " | Exists: " + fileExists +
                                    " | Type: " + mimeType);

                            audioList.add(mediaItem);
                            fileCount++;

                        } catch (Exception e) {
                            Log.e("MediaScanner", "❌ Error reading audio file: " + e.getMessage());
                        }
                    } while (cursor.moveToNext());

                    Log.d("MediaScanner", "✅ Successfully loaded " + fileCount + " audio files");
                } else {
                    Log.d("MediaScanner", "ℹ️ No audio files found in cursor");
                }
            } else {
                Log.e("MediaScanner", "❌ Audio cursor is null");
            }
        } catch (SecurityException e) {
            Log.e("MediaScanner", "❌ SecurityException - Permission denied: " + e.getMessage());
        } catch (Exception e) {
            Log.e("MediaScanner", "❌ Error reading audio files: " + e.getMessage());
            e.printStackTrace();
        }

        return audioList;
    }

    public List<MediaItem> getVideoFiles() {
        List<MediaItem> videoList = new ArrayList<>();

        if (!hasPermissions()) {
            Log.e("MediaScanner", "❌ No permissions to read media files");
            return videoList;
        }

        Log.d("MediaScanner", "🔍 Scanning for video files...");

        String[] projection = {
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.TITLE,
                MediaStore.Video.Media.ARTIST,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.DATA,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.MIME_TYPE
        };

        try (Cursor cursor = context.getContentResolver().query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                MediaStore.Video.Media.TITLE + " ASC")) {

            if (cursor != null) {
                Log.d("MediaScanner", "✅ Video cursor created, count: " + cursor.getCount());

                if (cursor.moveToFirst()) {
                    int idColumn = cursor.getColumnIndex(MediaStore.Video.Media._ID);
                    int titleColumn = cursor.getColumnIndex(MediaStore.Video.Media.TITLE);
                    int artistColumn = cursor.getColumnIndex(MediaStore.Video.Media.ARTIST);
                    int durationColumn = cursor.getColumnIndex(MediaStore.Video.Media.DURATION);
                    int dataColumn = cursor.getColumnIndex(MediaStore.Video.Media.DATA);
                    int sizeColumn = cursor.getColumnIndex(MediaStore.Video.Media.SIZE);
                    int mimeTypeColumn = cursor.getColumnIndex(MediaStore.Video.Media.MIME_TYPE);

                    int fileCount = 0;
                    do {
                        try {
                            long id = cursor.getLong(idColumn);
                            String title = cursor.getString(titleColumn);
                            String artist = cursor.getString(artistColumn);
                            long duration = cursor.getLong(durationColumn);
                            String filePath = cursor.getString(dataColumn);
                            long fileSize = cursor.getLong(sizeColumn);
                            String mimeType = cursor.getString(mimeTypeColumn);

                            if (title == null) title = "Unknown Video";
                            if (artist == null) artist = "Unknown Artist";

                            // Check if file actually exists
                            boolean fileExists = false;
                            if (filePath != null) {
                                File file = new File(filePath);
                                fileExists = file.exists();
                                if (!fileExists) {
                                    Log.w("MediaScanner", "⚠️ Video file doesn't exist: " + filePath);
                                }
                            }

                            // Create both content URI and file path options
                            Uri contentUri = ContentUris.withAppendedId(
                                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id);

                            // Use file path if it exists, otherwise use content URI
                            String playPath = fileExists ? filePath : contentUri.toString();

                            MediaItem mediaItem = new MediaItem(
                                    id, title, artist, null, duration,
                                    playPath,
                                    null, true
                            );

                            // Set additional info for debugging
                            mediaItem.setFileSize(fileSize);
                            mediaItem.setMimeType(mimeType);
                            mediaItem.setFileExists(fileExists);

                            Log.d("MediaScanner", "🎥 Found: " + title +
                                    " | Path: " + playPath +
                                    " | Size: " + fileSize +
                                    " | Exists: " + fileExists +
                                    " | Type: " + mimeType);

                            videoList.add(mediaItem);
                            fileCount++;

                        } catch (Exception e) {
                            Log.e("MediaScanner", "❌ Error reading video file: " + e.getMessage());
                        }
                    } while (cursor.moveToNext());

                    Log.d("MediaScanner", "✅ Successfully loaded " + fileCount + " video files");
                } else {
                    Log.d("MediaScanner", "ℹ️ No video files found in cursor");
                }
            } else {
                Log.e("MediaScanner", "❌ Video cursor is null");
            }
        } catch (SecurityException e) {
            Log.e("MediaScanner", "❌ SecurityException - Permission denied: " + e.getMessage());
        } catch (Exception e) {
            Log.e("MediaScanner", "❌ Error reading video files: " + e.getMessage());
            e.printStackTrace();
        }

        return videoList;
    }

    private boolean hasPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED;
        } else {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }
    }

    private String getAlbumArt(long albumId) {
        if (albumId >= 0) {
            Uri albumArtUri = Uri.parse("content://media/external/audio/albumart");
            return ContentUris.withAppendedId(albumArtUri, albumId).toString();
        }
        return null;
    }
}