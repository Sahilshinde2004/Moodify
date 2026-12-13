
package service;

import model.Song;
import java.util.ArrayList;
import java.util.List;

public class MusicService {

    private List<Song> musicLibrary;

    // Constructor
    public MusicService() {
        musicLibrary = new ArrayList<>();
    }

    // Add song to library
    public void addSong(Song song) {
        musicLibrary.add(song);
    }

    // Get all songs
    public List<Song> getAllSongs() {
        return new ArrayList<>(musicLibrary);
    }

    // Search songs by name
    public List<Song> searchSong(String songName) {

        List<Song> results = new ArrayList<>();

        for (Song song : musicLibrary) {

            if (song.getSongName()
                    .toLowerCase()
                    .contains(songName.toLowerCase())) {

                results.add(song);
            }
        }

        return results;
    }

    // Search songs by artist
    public List<Song> searchSongByArtist(String artistName) {

        List<Song> results = new ArrayList<>();

        for (Song song : musicLibrary) {

            if (song.getArtistName()
                    .toLowerCase()
                    .contains(artistName.toLowerCase())) {

                results.add(song);
            }
        }

        return results;
    }

}
