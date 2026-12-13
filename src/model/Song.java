package model;

public class Song {

    private String songName;
    private String artistName;
    private String mood;
    private String genre;
    private int duration;

    // Constructor
    public Song(String songName, String artistName,
                String mood, String genre, int duration) {

        this.songName = songName;
        this.artistName = artistName;
        this.mood = mood;
        this.genre = genre;
        this.duration = duration;
    }

    // Getters
    public String getSongName() {
        return songName;
    }

    public String getArtistName() {
        return artistName;
    }

    public String getMood() {
        return mood;
    }

    public String getGenre() {
        return genre;
    }

    public int getDuration() {
        return duration;
    }

    // Display song details
    public void displaySong() {
        System.out.println("Song: " + songName);
        System.out.println("Artist: " + artistName);
        System.out.println("Mood: " + mood);
        System.out.println("Genre: " + genre);
        System.out.println("Duration: " + duration + " seconds");
    }
}