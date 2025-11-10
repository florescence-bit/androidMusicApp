package com.san.musicapp;

import android.content.ContentUris;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private MediaPlayer mediaPlayer;
    private ImageView albumArtImageView;
    private TextView songTitleTextView, songArtistTextView, currentTimeTextView, totalTimeTextView;
    private SeekBar songSeekBar;
    private ImageButton downButton, menuButton, lyricsButton, favoriteButton, addToPlaylistButton, previousButton, playPauseButton, nextButton, shuffleButton, repeatButton;

    private MusicPlayerState playerState = MusicPlayerState.getInstance();
    private ArrayList<Song> playbackQueue;
    private int currentSongIndex = -1;
    private Handler handler = new Handler();

    private boolean isShuffling = false;
    private boolean isRepeating = false;
    private boolean isFavorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        albumArtImageView = findViewById(R.id.albumArtImageView);
        songTitleTextView = findViewById(R.id.songTitleTextView);
        songArtistTextView = findViewById(R.id.songArtistTextView);
        currentTimeTextView = findViewById(R.id.currentTimeTextView);
        totalTimeTextView = findViewById(R.id.totalTimeTextView);
        songSeekBar = findViewById(R.id.songSeekBar);
        downButton = findViewById(R.id.downButton);
        menuButton = findViewById(R.id.menuButton);
        lyricsButton = findViewById(R.id.lyricsButton);
        favoriteButton = findViewById(R.id.favoriteButton);
        addToPlaylistButton = findViewById(R.id.addToPlaylistButton);
        previousButton = findViewById(R.id.previousButton);
        playPauseButton = findViewById(R.id.playPauseButton);
        nextButton = findViewById(R.id.nextButton);
        shuffleButton = findViewById(R.id.shuffleButton);
        repeatButton = findViewById(R.id.repeatButton);

        songTitleTextView.setSelected(true); // Enable marquee effect

        downButton.setOnClickListener(v -> finish());
        menuButton.setOnClickListener(v -> Toast.makeText(this, "Menu clicked", Toast.LENGTH_SHORT).show());
        lyricsButton.setOnClickListener(v -> Toast.makeText(this, "Lyrics clicked", Toast.LENGTH_SHORT).show());
        addToPlaylistButton.setOnClickListener(v -> Toast.makeText(this, "Add to playlist clicked", Toast.LENGTH_SHORT).show());
        favoriteButton.setOnClickListener(v -> toggleFavorite());
        playPauseButton.setOnClickListener(v -> togglePlayPause());
        nextButton.setOnClickListener(v -> playNextSong());
        previousButton.setOnClickListener(v -> playPreviousSong());
        shuffleButton.setOnClickListener(v -> toggleShuffle());
        repeatButton.setOnClickListener(v -> toggleRepeat());

        songSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        updateShuffleAndRepeatButtons();
        handleIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (intent != null && "PLAY".equals(intent.getAction())) {
            playbackQueue = playerState.getPlaybackQueue();
            currentSongIndex = playerState.getCurrentSongIndex();
            playSong(currentSongIndex);
        }
    }

    private void playSong(int songIndex) {
        if (songIndex < 0 || playbackQueue == null || songIndex >= playbackQueue.size()) return;

        currentSongIndex = songIndex;
        playerState.setCurrentSongIndex(songIndex);
        Song song = playbackQueue.get(songIndex);

        if (mediaPlayer != null) {
            mediaPlayer.release();
        }

        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(song.getPath());
            mediaPlayer.prepare();
            mediaPlayer.setOnCompletionListener(mp -> playNextSong());
            updateUI(song);
            mediaPlayer.start();
            playPauseButton.setImageResource(android.R.drawable.ic_media_pause);
            updateProgressBar();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void togglePlayPause() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                playPauseButton.setImageResource(android.R.drawable.ic_media_play);
            } else {
                mediaPlayer.start();
                playPauseButton.setImageResource(android.R.drawable.ic_media_pause);
                updateProgressBar();
            }
        }
    }

    private void playNextSong() {
        if (isRepeating) {
            playSong(currentSongIndex);
            return;
        }
        if (isShuffling) {
            currentSongIndex = new Random().nextInt(playbackQueue.size());
        } else {
            currentSongIndex = (currentSongIndex + 1) % playbackQueue.size();
        }
        playSong(currentSongIndex);
    }

    private void playPreviousSong() {
        if (isShuffling) {
            currentSongIndex = new Random().nextInt(playbackQueue.size());
        } else {
            currentSongIndex = (currentSongIndex - 1 + playbackQueue.size()) % playbackQueue.size();
        }
        playSong(currentSongIndex);
    }

    private void toggleShuffle() {
        isShuffling = !isShuffling;
        if(isShuffling) {
            Collections.shuffle(playbackQueue);
            Song currentSong = playerState.getPlaybackQueue().get(currentSongIndex);
            currentSongIndex = playbackQueue.indexOf(currentSong);
        }
        updateShuffleAndRepeatButtons();
        Toast.makeText(this, isShuffling ? getString(R.string.shuffle_on) : getString(R.string.shuffle_off), Toast.LENGTH_SHORT).show();
    }

    private void toggleRepeat() {
        isRepeating = !isRepeating;
        updateShuffleAndRepeatButtons();
        Toast.makeText(this, isRepeating ? getString(R.string.repeat_on) : getString(R.string.repeat_off), Toast.LENGTH_SHORT).show();
    }

    private void toggleFavorite() {
        isFavorite = !isFavorite;
        if(isFavorite) {
            favoriteButton.setImageResource(android.R.drawable.star_on);
        } else {
            favoriteButton.setImageResource(android.R.drawable.star_off);
        }
    }

    private void updateShuffleAndRepeatButtons() {
        if (isShuffling) {
            shuffleButton.setAlpha(1.0f);
        } else {
            shuffleButton.setAlpha(0.5f);
        }

        if (isRepeating) {
            repeatButton.setAlpha(1.0f);
        } else {
            repeatButton.setAlpha(0.5f);
        }
    }

    private void updateUI(Song song) {
        songTitleTextView.setText(song.getTitle());
        songArtistTextView.setText(song.getArtist());
        Glide.with(this).load(Uri.parse(song.getAlbumArtUriString())).placeholder(R.mipmap.music).into(albumArtImageView);
        totalTimeTextView.setText(formatDuration(mediaPlayer.getDuration()));
        songSeekBar.setMax(mediaPlayer.getDuration());
    }

    private void updateProgressBar() {
        if (mediaPlayer != null) {
            songSeekBar.setProgress(mediaPlayer.getCurrentPosition());
            currentTimeTextView.setText(formatDuration(mediaPlayer.getCurrentPosition()));
            if (mediaPlayer.isPlaying()) {
                handler.postDelayed(this::updateProgressBar, 1000);
            }
        }
    }

    private String formatDuration(long duration) {
        long minutes = TimeUnit.MILLISECONDS.toMinutes(duration);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(duration) -
                TimeUnit.MINUTES.toSeconds(minutes);
        return String.format("%d:%02d", minutes, seconds);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
