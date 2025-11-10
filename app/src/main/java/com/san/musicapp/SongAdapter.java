package com.san.musicapp;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;

import java.util.ArrayList;

public class SongAdapter extends ArrayAdapter<Song> {

    public SongAdapter(Context context, ArrayList<Song> songs) {
        super(context, 0, songs);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.list_item_song, parent, false);
        }

        Song song = getItem(position);

        ImageView albumArtImageView = convertView.findViewById(R.id.albumArtImageView);
        TextView songTitleTextView = convertView.findViewById(R.id.songTitleTextView);
        TextView songArtistTextView = convertView.findViewById(R.id.songArtistTextView);
        ImageButton playButton = convertView.findViewById(R.id.playButton);

        if (song != null) {
            songTitleTextView.setText(song.getTitle());
            songArtistTextView.setText(song.getArtist());

            int cornerRadius = (int) (8 * getContext().getResources().getDisplayMetrics().density);

            Glide.with(getContext())
                    .load(Uri.parse(song.getAlbumArtUriString()))
                    .apply(new RequestOptions().transform(new RoundedCorners(cornerRadius)))
                    .placeholder(R.mipmap.music)
                    .into(albumArtImageView);

            playButton.setOnClickListener(v -> {
                if (getContext() instanceof SongListActivity) {
                    ((SongListActivity) getContext()).onSongClicked(position);
                }
            });
            
            convertView.setOnClickListener(v -> {
                if (getContext() instanceof SongListActivity) {
                    ((SongListActivity) getContext()).onSongClicked(position);
                }
            });
        }

        return convertView;
    }
}
