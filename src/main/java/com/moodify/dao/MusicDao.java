package com.moodify.dao;

import com.moodify.database.DatabaseConnection;
import com.moodify.model.ListeningEntry;
import com.moodify.model.Mood;
import com.moodify.model.Song;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public final class MusicDao implements MusicRepository {
    @Override
    public List<Mood> findMoods() throws SQLException {
        String sql = "SELECT mood_id, name FROM moods ORDER BY mood_id";
        List<Mood> moods = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                moods.add(new Mood(results.getInt("mood_id"), results.getString("name")));
            }
        }
        return moods;
    }

    @Override
    public List<Song> findRecommendations(Mood mood) throws SQLException {
        String sql = """
                SELECT s.song_id, s.title, s.artist, s.album, s.duration_seconds
                FROM songs s
                JOIN song_moods sm ON sm.song_id = s.song_id
                WHERE sm.mood_id = ?
                ORDER BY s.title, s.artist
                """;
        List<Song> songs = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, mood.id());
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    songs.add(readSong(results));
                }
            }
        }
        return songs;
    }

    @Override
    public List<Song> findFavorites() throws SQLException {
        String sql = """
                SELECT s.song_id, s.title, s.artist, s.album, s.duration_seconds
                FROM favorites f
                JOIN songs s ON s.song_id = f.song_id
                ORDER BY f.saved_at DESC, s.title
                """;
        List<Song> songs = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                songs.add(readSong(results));
            }
        }
        return songs;
    }

    @Override
    public List<ListeningEntry> findListeningHistory() throws SQLException {
        String sql = """
                SELECT s.title, s.artist, m.name AS mood_name, h.played_at
                FROM listening_history h
                JOIN songs s ON s.song_id = h.song_id
                LEFT JOIN moods m ON m.mood_id = h.mood_id
                ORDER BY h.played_at DESC
                LIMIT 100
                """;
        List<ListeningEntry> entries = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                Timestamp playedAt = results.getTimestamp("played_at");
                entries.add(new ListeningEntry(
                        results.getString("title"),
                        results.getString("artist"),
                        results.getString("mood_name"),
                        playedAt.toLocalDateTime()));
            }
        }
        return entries;
    }

    @Override
    public boolean saveFavorite(Song song) throws SQLException {
        String sql = "INSERT IGNORE INTO favorites (song_id) VALUES (?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, song.id());
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public void recordListening(Song song, Mood mood) throws SQLException {
        String sql = "INSERT INTO listening_history (song_id, mood_id) VALUES (?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, song.id());
            if (mood == null) {
                statement.setNull(2, Types.INTEGER);
            } else {
                statement.setInt(2, mood.id());
            }
            statement.executeUpdate();
        }
    }

    @Override
    public void recordListening(Song song) throws SQLException {
        recordListening(song, null);
    }

    private Song readSong(ResultSet results) throws SQLException {
        int duration = results.getInt("duration_seconds");
        Integer durationSeconds = results.wasNull() ? null : duration;
        return new Song(
                results.getInt("song_id"),
                results.getString("title"),
                results.getString("artist"),
                results.getString("album"),
                durationSeconds);
    }
}
