package com.moodify.model;

public record Mood(int id, String name) {
    @Override
    public String toString() {
        return name;
    }
}
