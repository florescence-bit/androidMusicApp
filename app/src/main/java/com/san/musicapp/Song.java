package com.san.musicapp;

import java.io.Serializable;

public class Song implements Serializable {
    private long id;
    private String title;
    private String artist;
    private String path;
    private String albumArtUriString;

    public Song(long id, String title, String artist, String path, String albumArtUriString) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.path = path;
        this.albumArtUriString = albumArtUriString;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public String getPath() {
        return path;
    }

    public String getAlbumArtUriString() {
        return albumArtUriString;
    }
}
