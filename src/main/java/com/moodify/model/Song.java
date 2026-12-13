package com.moodify.model;

public record Song(int id, String title, String artist, String album, Integer durationSeconds) {
    @Override
    public String toString() {
        return title + " - " + artist;
    }
}
