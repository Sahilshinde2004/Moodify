package com.moodify.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record ListeningEntry(String title, String artist, String mood, LocalDateTime playedAt) {
    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    public String toString() {
        String moodText = mood == null ? "Mood not recorded" : "Mood: " + mood;
        return playedAt.format(DISPLAY_FORMAT) + " | " + title + " - " + artist + " | " + moodText;
    }
}
