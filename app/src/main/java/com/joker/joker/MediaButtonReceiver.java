package com.joker.joker;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.view.KeyEvent;

public class MediaButtonReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_MEDIA_BUTTON.equals(intent.getAction())) {
            KeyEvent keyEvent = intent.getParcelableExtra(Intent.EXTRA_KEY_EVENT);
            if (keyEvent != null && keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
                MediaPlayerService service = MediaPlayerService.getInstance();
                if (service != null) {
                    switch (keyEvent.getKeyCode()) {
                        case KeyEvent.KEYCODE_MEDIA_PLAY:
                        case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:
                            if (MediaPlayerService.isPlaying()) {
                                service.pause(); // This will now work since pause() is public
                            } else {
                                service.play(); // This will now work since play() is public
                            }
                            break;
                        case KeyEvent.KEYCODE_MEDIA_NEXT:
                            service.playNext(); // This will now work since playNext() is public
                            break;
                        case KeyEvent.KEYCODE_MEDIA_PREVIOUS:
                            service.playPrevious(); // This will now work since playPrevious() is public
                            break;
                        case KeyEvent.KEYCODE_MEDIA_STOP:
                            service.stopSelf();
                            break;
                    }
                } else {
                    // Service not running, start it and play
                    Intent serviceIntent = new Intent(context, MediaPlayerService.class);
                    serviceIntent.setAction(MediaPlayerService.ACTION_PLAY);
                    context.startService(serviceIntent);
                }
            }
        }
    }
}