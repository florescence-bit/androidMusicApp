package com.san.musicapp;

import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class SongListActivity extends AppCompatActivity {

    private ListView songListView;
    private SongAdapter adapter;
    private MusicPlayerState playerState = MusicPlayerState.getInstance();
    private ArrayList<Song> masterSongList = new ArrayList<>();
    private ArrayList<Song> displayedSongList = new ArrayList<>();

    private EditText searchEditText;
    private ImageButton searchButton, sortButton, shuffleAllButton;
    private TextView appNameTextView, sortText;

    private static final int PERMISSION_REQUEST_CODE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_song_list);

        songListView = findViewById(R.id.songListView);
        searchEditText = findViewById(R.id.searchEditText);
        searchButton = findViewById(R.id.searchButton);
        sortButton = findViewById(R.id.sortButton);
        shuffleAllButton = findViewById(R.id.shuffleAllButton);
        appNameTextView = findViewById(R.id.appNameTextView);
        sortText = findViewById(R.id.sortText);

        adapter = new SongAdapter(this, displayedSongList);
        songListView.setAdapter(adapter);

        searchButton.setOnClickListener(v -> toggleSearch());
        sortButton.setOnClickListener(v -> showSortMenu());
        shuffleAllButton.setOnClickListener(v -> shuffleAndPlayAll());

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterSongs(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        if (masterSongList.isEmpty()) {
            checkAndRequestPermissions();
        }
    }

    public void onSongClicked(int position) {
        playerState.setPlaybackQueue(displayedSongList);
        playerState.setCurrentSongIndex(position);

        Intent intent = new Intent(SongListActivity.this, MainActivity.class);
        intent.setAction("PLAY");
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
    }

    private void toggleSearch() {
        if (searchEditText.getVisibility() == View.GONE) {
            searchEditText.setVisibility(View.VISIBLE);
            appNameTextView.setVisibility(View.GONE);
            searchEditText.requestFocus();
        } else {
            searchEditText.setVisibility(View.GONE);
            appNameTextView.setVisibility(View.VISIBLE);
        }
    }

    private void showSortMenu() {
        PopupMenu popup = new PopupMenu(this, sortButton);
        popup.getMenuInflater().inflate(R.menu.sort_menu, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.sort_by_name) {
                sortSongs(Comparator.comparing(Song::getTitle));
                sortText.setText("Name");
                return true;
            } else if (itemId == R.id.sort_by_artist) {
                sortSongs(Comparator.comparing(Song::getArtist));
                sortText.setText("Artist");
                return true;
            } else if (itemId == R.id.sort_by_date) {
                sortSongs(Comparator.comparing(Song::getId).reversed());
                sortText.setText("Date");
                return true;
            } else {
                return false;
            }
        });
        popup.show();
    }

    private void sortSongs(Comparator<Song> comparator) {
        Collections.sort(displayedSongList, comparator);
        adapter.notifyDataSetChanged();
    }

    private void filterSongs(String query) {
        displayedSongList.clear();
        if (query.isEmpty()) {
            displayedSongList.addAll(masterSongList);
        } else {
            for (Song song : masterSongList) {
                if (song.getTitle().toLowerCase().contains(query.toLowerCase()) || song.getArtist().toLowerCase().contains(query.toLowerCase())) {
                    displayedSongList.add(song);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void shuffleAndPlayAll() {
        if (!masterSongList.isEmpty()) {
            ArrayList<Song> shuffledList = new ArrayList<>(masterSongList);
            Collections.shuffle(shuffledList);
            playerState.setPlaybackQueue(shuffledList);
            playerState.setCurrentSongIndex(0);
            Intent intent = new Intent(SongListActivity.this, MainActivity.class);
            intent.setAction("PLAY");
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
        }
    }

    private void checkAndRequestPermissions() {
        String[] permissions;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions = new String[]{Manifest.permission.READ_MEDIA_AUDIO};
        } else {
            permissions = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};
        }

        boolean permissionsGranted = true;
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                permissionsGranted = false;
                break;
            }
        }

        if (!permissionsGranted) {
            ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE);
        } else {
            loadAudioFiles();
        }
    }

    private void loadAudioFiles() {
        ContentResolver contentResolver = getContentResolver();
        Uri uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.DATA,
                MediaStore.Audio.Media.ALBUM_ID
        };
        String selection = MediaStore.Audio.Media.IS_MUSIC + "!= 0";
        Cursor cursor = contentResolver.query(uri, projection, selection, null, null);

        masterSongList.clear();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE));
                String artist = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST));
                String path = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA));
                long albumId = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID));
                String albumArtUriString = ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart"), albumId).toString();
                masterSongList.add(new Song(id, title, artist, path, albumArtUriString));
            }
            cursor.close();
        }
        playerState.setSongList(masterSongList);
        filterSongs("");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int grantResult : grantResults) {
                if (grantResult != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                loadAudioFiles();
            } else {
                Toast.makeText(this, getString(R.string.permission_denied), Toast.LENGTH_LONG).show();
            }
        }
    }
}
