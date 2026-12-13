package com.moodify.dao;

import com.moodify.model.ListeningEntry;
import com.moodify.model.Mood;
import com.moodify.model.Song;

import java.sql.SQLException;
import java.util.List;

public interface MusicRepository {
    List<Mood> findMoods() throws SQLException;

    List<Song> findRecommendations(Mood mood) throws SQLException;

    List<Song> findFavorites() throws SQLException;

    List<ListeningEntry> findListeningHistory() throws SQLException;

    boolean saveFavorite(Song song) throws SQLException;

    void recordListening(Song song, Mood mood) throws SQLException;

    void recordListening(Song song) throws SQLException;
}
