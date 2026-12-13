package com.moodify.dao;

import com.moodify.model.ListeningEntry;
import com.moodify.model.Mood;
import com.moodify.model.Song;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DemoMusicRepository implements MusicRepository {
    private static final List<Mood> MOODS = List.of(
            new Mood(1, "Happy"),
            new Mood(2, "Sad"),
            new Mood(3, "Relaxed"),
            new Mood(4, "Energetic"),
            new Mood(5, "Romantic"));

    private static final Map<Integer, List<Song>> SONGS_BY_MOOD = Map.of(
            1, List.of(
                    new Song(1, "Love You Zindagi", "Jasleen Royal", "Demo audio", 205),
                    new Song(2, "Uptown Funk", "Mark Ronson ft. Bruno Mars", "Demo audio", 192)),
            2, List.of(
                    new Song(3, "Agar Tum Saath Ho", "Alka Yagnik & Arijit Singh", "Demo audio", 228),
                    new Song(4, "Someone Like You", "Adele", "Demo audio", 214)),
            3, List.of(
                    new Song(5, "Photograph", "Ed Sheeran", "Demo audio", 240),
                    new Song(6, "Perfect", "Ed Sheeran", "Demo audio", 198)),
            4, List.of(
                    new Song(7, "Believer", "Imagine Dragons", "Demo audio", 221),
                    new Song(8, "Zinda", "Siddharth Mahadevan", "Demo audio", 207)),
            5, List.of(
                    new Song(9, "Raataan Lambiyan", "Jubin Nautiyal & Asees Kaur", "Demo audio", 232),
                    new Song(10, "Perfect Duet", "Ed Sheeran & Beyoncé", "Demo audio", 216)));

    private final Map<Integer, Song> favorites = new LinkedHashMap<>();
    private final List<ListeningEntry> history = new ArrayList<>();

    @Override
    public List<Mood> findMoods() {
        return MOODS;
    }

    @Override
    public List<Song> findRecommendations(Mood mood) {
        return SONGS_BY_MOOD.getOrDefault(mood.id(), List.of());
    }

    @Override
    public List<Song> findFavorites() {
        List<Song> results = new ArrayList<>(favorites.values());
        java.util.Collections.reverse(results);
        return results;
    }

    @Override
    public List<ListeningEntry> findListeningHistory() {
        return List.copyOf(history);
    }

    @Override
    public boolean saveFavorite(Song song) {
        return favorites.putIfAbsent(song.id(), song) == null;
    }

    @Override
    public void recordListening(Song song, Mood mood) {
        history.add(0, new ListeningEntry(
                song.title(),
                song.artist(),
                mood == null ? null : mood.name(),
                LocalDateTime.now()));
    }

    @Override
    public void recordListening(Song song) throws SQLException {
        recordListening(song, null);
    }
}
