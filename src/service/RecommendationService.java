
package service;

import model.Mood;
import model.Song;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RecommendationService {

    private List<Song> songs;

    public RecommendationService() {
        songs = new ArrayList<>();
    }

    public void addSong(Song song) {
        songs.add(song);
    }

    // Recommend songs according to mood
    public List<Song> recommendSongs(Mood mood) {

        List<Song> recommended = new ArrayList<>();

        for (Song song : songs) {

            if (song.getMood().equalsIgnoreCase(mood.name())) {
                recommended.add(song);
            }
        }

        return recommended;
    }

    // Recommend one random song
    public Song getRandomSong() {

        if (songs.isEmpty()) {
            return null;
        }

        Random random = new Random();

        int randomIndex = random.nextInt(songs.size());

        return songs.get(randomIndex);
    }
}
