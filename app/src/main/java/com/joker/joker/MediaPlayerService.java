package com.joker.joker;

import android.app.Service;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.os.IBinder;
import android.os.Build;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.util.Log;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;
import android.support.v4.media.MediaMetadataCompat;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MediaPlayerService extends Service {

    private static final String CHANNEL_ID = "media_player_channel";
    private static final int NOTIFICATION_ID = 1;

    private MediaPlayer mediaPlayer;
    private MediaSessionCompat mediaSession;
    private static MediaItem currentMediaItem;
    private static List<MediaItem> mediaItems = new ArrayList<>();
    private static int currentPosition = 0;

    private static MediaPlayerService instance;

    // Broadcast actions
    public static final String ACTION_PLAY = "com.mediaplayer.ACTION_PLAY";
    public static final String ACTION_PAUSE = "com.mediaplayer.ACTION_PAUSE";
    public static final String ACTION_NEXT = "com.mediaplayer.ACTION_NEXT";
    public static final String ACTION_PREVIOUS = "com.mediaplayer.ACTION_PREVIOUS";
    public static final String ACTION_STOP = "com.mediaplayer.ACTION_STOP";

    // Broadcast receiver
    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action != null) {
                switch (action) {
                    case ACTION_PLAY:
                        play();
                        break;
                    case ACTION_PAUSE:
                        pause();
                        break;
                    case ACTION_NEXT:
                        playNext();
                        break;
                    case ACTION_PREVIOUS:
                        playPrevious();
                        break;
                    case ACTION_STOP:
                        stopSelf();
                        break;
                }
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        mediaPlayer = new MediaPlayer();
        setupMediaPlayer();
        setupMediaSession();
        createNotificationChannel();
        registerReceiver();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();
            if (ACTION_PLAY.equals(action)) {
                play();
            } else if (ACTION_PAUSE.equals(action)) {
                pause();
            } else if (ACTION_NEXT.equals(action)) {
                playNext();
            } else if (ACTION_PREVIOUS.equals(action)) {
                playPrevious();
            } else if (ACTION_STOP.equals(action)) {
                stopSelf();
            }
        }
        return START_STICKY;
    }

    private void setupMediaPlayer() {
        mediaPlayer.setOnCompletionListener(mp -> playNext());
        mediaPlayer.setOnErrorListener((mp, what, extra) -> {
            Log.e("MediaPlayerService", "MediaPlayer error: " + what + ", " + extra);
            return false;
        });
    }

    private void setupMediaSession() {
        mediaSession = new MediaSessionCompat(this, "MediaPlayerService");
        mediaSession.setCallback(new MediaSessionCompat.Callback() {
            @Override
            public void onPlay() {
                play();
            }

            @Override
            public void onPause() {
                pause();
            }

            @Override
            public void onSkipToNext() {
                playNext();
            }

            @Override
            public void onSkipToPrevious() {
                playPrevious();
            }

            @Override
            public void onStop() {
                stopSelf();
            }
        });

        mediaSession.setFlags(MediaSessionCompat.FLAG_HANDLES_MEDIA_BUTTONS |
                MediaSessionCompat.FLAG_HANDLES_TRANSPORT_CONTROLS);

        // Set initial playback state
        PlaybackStateCompat.Builder stateBuilder = new PlaybackStateCompat.Builder()
                .setActions(PlaybackStateCompat.ACTION_PLAY |
                        PlaybackStateCompat.ACTION_PAUSE |
                        PlaybackStateCompat.ACTION_SKIP_TO_NEXT |
                        PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS |
                        PlaybackStateCompat.ACTION_STOP);

        mediaSession.setPlaybackState(stateBuilder.build());
        mediaSession.setActive(true);
    }

    private void updateMediaSession() {
        if (mediaSession != null && currentMediaItem != null) {
            MediaMetadataCompat.Builder metadataBuilder = new MediaMetadataCompat.Builder()
                    .putString(MediaMetadataCompat.METADATA_KEY_TITLE, currentMediaItem.getTitle())
                    .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, currentMediaItem.getArtist())
                    .putString(MediaMetadataCompat.METADATA_KEY_ALBUM, currentMediaItem.getAlbum())
                    .putLong(MediaMetadataCompat.METADATA_KEY_DURATION, currentMediaItem.getDuration());

            mediaSession.setMetadata(metadataBuilder.build());

            PlaybackStateCompat.Builder stateBuilder = new PlaybackStateCompat.Builder()
                    .setActions(PlaybackStateCompat.ACTION_PLAY |
                            PlaybackStateCompat.ACTION_PAUSE |
                            PlaybackStateCompat.ACTION_SKIP_TO_NEXT |
                            PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS |
                            PlaybackStateCompat.ACTION_STOP)
                    .setState(mediaPlayer.isPlaying() ?
                                    PlaybackStateCompat.STATE_PLAYING :
                                    PlaybackStateCompat.STATE_PAUSED,
                            mediaPlayer.getCurrentPosition(),
                            1.0f);

            mediaSession.setPlaybackState(stateBuilder.build());
        }
    }

    private void registerReceiver() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(ACTION_PLAY);
        filter.addAction(ACTION_PAUSE);
        filter.addAction(ACTION_NEXT);
        filter.addAction(ACTION_PREVIOUS);
        filter.addAction(ACTION_STOP);
        registerReceiver(receiver, filter);
    }

    public void playMedia(MediaItem mediaItem) {
        // Find the position of the selected media item
        if (mediaItems.contains(mediaItem)) {
            currentPosition = mediaItems.indexOf(mediaItem);
        } else {
            // If not found, add it and set as current
            mediaItems.add(mediaItem);
            currentPosition = mediaItems.size() - 1;
        }
        currentMediaItem = mediaItem;
        play();
    }

    public void play() {
        if (currentMediaItem == null && !mediaItems.isEmpty()) {
            currentMediaItem = mediaItems.get(0);
            currentPosition = 0;
        }

        if (currentMediaItem != null) {
            try {
                if (mediaPlayer == null) {
                    mediaPlayer = new MediaPlayer();
                    setupMediaPlayer();
                }

                mediaPlayer.reset();

                String path = currentMediaItem.getPath();
                Log.d("MediaPlayerService", "Playing: " + currentMediaItem.getTitle());

                if (path.startsWith("content://")) {
                    Uri contentUri = Uri.parse(path);
                    mediaPlayer.setDataSource(getApplicationContext(), contentUri);
                } else {
                    mediaPlayer.setDataSource(path);
                }

                mediaPlayer.prepare();
                mediaPlayer.start();

                updateNotification();
                updateMediaSession();
                sendPlaybackStateBroadcast(true);

                Log.d("MediaPlayerService", "Playback started successfully");

            } catch (Exception e) {
                Log.e("MediaPlayerService", "Error playing media: " + e.getMessage());
                e.printStackTrace();
                // Show error to user
                sendPlaybackErrorBroadcast(e.getMessage());
            }
        }
    }

    private void sendPlaybackErrorBroadcast(String errorMessage) {
        Intent intent = new Intent("MEDIA_PLAYBACK_ERROR");
        intent.putExtra("error_message", errorMessage);
        sendBroadcast(intent);
    }

    private void tryFallbackPlayback() {
        // Try to find a playable media file
        if (!mediaItems.isEmpty()) {
            for (int i = 0; i < mediaItems.size(); i++) {
                try {
                    MediaItem item = mediaItems.get(i);
                    mediaPlayer.reset();

                    if (item.getPath().startsWith("content://")) {
                        Uri contentUri = Uri.parse(item.getPath());
                        mediaPlayer.setDataSource(getApplicationContext(), contentUri);
                    } else {
                        mediaPlayer.setDataSource(item.getPath());
                    }

                    mediaPlayer.prepare();
                    mediaPlayer.start();
                    currentMediaItem = item;
                    currentPosition = i;
                    updateNotification();
                    updateMediaSession();
                    sendPlaybackStateBroadcast(true);
                    Log.d("MediaPlayerService", "Fallback playback successful: " + item.getTitle());
                    break;
                } catch (Exception e) {
                    Log.e("MediaPlayerService", "Fallback failed for: " + mediaItems.get(i).getTitle());
                }
            }
        }
    }

    public void pause() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            updateNotification();
            updateMediaSession();
            sendPlaybackStateBroadcast(false);
        }
    }

    public void playNext() {
        if (!mediaItems.isEmpty()) {
            currentPosition = (currentPosition + 1) % mediaItems.size();
            currentMediaItem = mediaItems.get(currentPosition);
            play();
        }
    }

    public void playPrevious() {
        if (!mediaItems.isEmpty()) {
            currentPosition = (currentPosition - 1 + mediaItems.size()) % mediaItems.size();
            currentMediaItem = mediaItems.get(currentPosition);
            play();
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Media Player",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Media playback controls");
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    private void updateNotification() {
        Notification notification = createNotification();
        startForeground(NOTIFICATION_ID, notification);
    }

    private Notification createNotification() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setAction(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Create actions
        PendingIntent previousPending = createPendingIntent(ACTION_PREVIOUS);
        PendingIntent playPending = createPendingIntent(mediaPlayer != null && mediaPlayer.isPlaying() ? ACTION_PAUSE : ACTION_PLAY);
        PendingIntent nextPending = createPendingIntent(ACTION_NEXT);
        PendingIntent stopPending = createPendingIntent(ACTION_STOP);

        int playPauseIcon = (mediaPlayer != null && mediaPlayer.isPlaying()) ? R.drawable.ic_pause : R.drawable.ic_play;

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_music_note)
                .setContentTitle(currentMediaItem != null ? currentMediaItem.getTitle() : "Media Player")
                .setContentText(currentMediaItem != null ? currentMediaItem.getArtist() : "No media playing")
                .setContentIntent(pendingIntent)
                .setStyle(new androidx.media.app.NotificationCompat.MediaStyle()
                        .setShowActionsInCompactView(0, 1, 2))
                .addAction(R.drawable.ic_skip_previous, "Previous", previousPending)
                .addAction(playPauseIcon, (mediaPlayer != null && mediaPlayer.isPlaying()) ? "Pause" : "Play", playPending)
                .addAction(R.drawable.ic_skip_next, "Next", nextPending)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .build();
    }

    private PendingIntent createPendingIntent(String action) {
        Intent intent = new Intent(this, MediaPlayerService.class);
        intent.setAction(action);

        return PendingIntent.getService(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private void sendPlaybackStateBroadcast(boolean isPlaying) {
        Intent intent = new Intent("MEDIA_PLAYBACK_STATE_CHANGED");
        intent.putExtra("is_playing", isPlaying);
        intent.putExtra("current_media", currentMediaItem);
        sendBroadcast(intent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
        if (mediaSession != null) {
            mediaSession.setActive(false);
            mediaSession.release();
        }
        try {
            unregisterReceiver(receiver);
        } catch (IllegalArgumentException e) {
            // Receiver was not registered
        }
        instance = null;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    // Static methods for external access
    public static MediaPlayerService getInstance() {
        return instance;
    }

    public static MediaItem getCurrentMediaItem() {
        return currentMediaItem;
    }

    public static void setCurrentMediaItem(MediaItem mediaItem) {
        currentMediaItem = mediaItem;
    }

    public static void setMediaItems(List<MediaItem> items) {
        mediaItems.clear();
        mediaItems.addAll(items);
    }

    public static boolean isPlaying() {
        return instance != null && instance.mediaPlayer != null && instance.mediaPlayer.isPlaying();
    }
}