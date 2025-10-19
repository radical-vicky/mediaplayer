package com.joker.joker;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;
    public static final int PERMISSION_REQUEST_CODE = 100; // Make this public

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNavigation = findViewById(R.id.bottom_navigation);

        // Check and request permissions
        if (checkPermissions()) {
            // Permissions already granted, setup app
            setupApp();
        } else {
            // Request permissions
            requestPermissions();
        }
    }

    private boolean checkPermissions() {
        List<String> permissionsNeeded = new ArrayList<>();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ (API 33+) - Use new media permissions
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.READ_MEDIA_AUDIO);
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_VIDEO) != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.READ_MEDIA_VIDEO);
            }
        } else {
            // Android 12 and below - Use storage permission
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            }
        }

        return permissionsNeeded.isEmpty();
    }

    // Change from private to public
    public void requestPermissions() {
        List<String> permissionsToRequest = new ArrayList<>();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+
            permissionsToRequest.add(Manifest.permission.READ_MEDIA_AUDIO);
            permissionsToRequest.add(Manifest.permission.READ_MEDIA_VIDEO);
        } else {
            // Android 12 and below
            permissionsToRequest.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }

        ActivityCompat.requestPermissions(this,
                permissionsToRequest.toArray(new String[0]),
                PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                // Permissions granted, setup app
                setupApp();
                // Refresh the current fragment
                refreshCurrentFragment();
                Snackbar.make(bottomNavigation, "Permissions granted!", Snackbar.LENGTH_SHORT).show();
            } else {
                // Permissions denied
                Snackbar.make(bottomNavigation, "Permissions are required to access your media files", Snackbar.LENGTH_LONG)
                        .setAction("RETRY", v -> requestPermissions())
                        .show();
                // Still setup app but show permission messages in fragments
                setupApp();
            }
        }
    }

    private void setupApp() {
        setupBottomNavigation();
        showMusicFragment();
    }

    private void refreshCurrentFragment() {
        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
        if (currentFragment instanceof MusicFragment) {
            MusicFragment musicFragment = (MusicFragment) currentFragment;
            musicFragment.refreshMusic();
        } else if (currentFragment instanceof VideosFragment) {
            VideosFragment videosFragment = (VideosFragment) currentFragment;
            videosFragment.refreshVideos();
        }
    }

    private void setupBottomNavigation() {
        bottomNavigation.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.navigation_music) {
                showMusicFragment();
                return true;
            } else if (itemId == R.id.navigation_videos) {
                showVideosFragment();
                return true;
            } else if (itemId == R.id.navigation_player) {
                showPlayerFragment();
                return true;
            }
            return false;
        });
    }

    public void showMusicFragment() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new MusicFragment())
                .commit();
    }

    public void showVideosFragment() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new VideosFragment())
                .commit();
    }

    public void showPlayerFragment() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new PlayerFragment())
                .commit();
    }
}