package com.san.musicapp;

import java.util.ArrayList;

public class MusicPlayerState {
    private static MusicPlayerState instance;
    private ArrayList<Song> songList;       // Master list of all songs on the device
    private ArrayList<Song> playbackQueue;  // The current list of songs to be played
    private int currentSongIndex = -1;

    private MusicPlayerState() {
        songList = new ArrayList<>();
        playbackQueue = new ArrayList<>();
    }

    public static synchronized MusicPlayerState getInstance() {
        if (instance == null) {
            instance = new MusicPlayerState();
        }
        return instance;
    }

    public ArrayList<Song> getSongList() {
        return songList;
    }

    public void setSongList(ArrayList<Song> songList) {
        this.songList = songList;
        // By default, the playback queue is the full list
        if (this.playbackQueue.isEmpty()) {
            this.playbackQueue = new ArrayList<>(songList);
        }
    }

    public ArrayList<Song> getPlaybackQueue() {
        return playbackQueue;
    }

    public void setPlaybackQueue(ArrayList<Song> playbackQueue) {
        this.playbackQueue = new ArrayList<>(playbackQueue);
    }

    public int getCurrentSongIndex() {
        return currentSongIndex;
    }

    public void setCurrentSongIndex(int currentSongIndex) {
        this.currentSongIndex = currentSongIndex;
    }
}
