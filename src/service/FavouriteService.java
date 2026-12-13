
package service;

import java.util.ArrayList;
import java.util.List;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import model.Song;

public class FavouriteService {

    private List<Song> favouriteSongs;

    private final Path filePath = Paths.get("favourites.txt");

    public FavouriteService() {

        favouriteSongs = new ArrayList<>();

        loadFavourites();
    }

    // Add favourite song
    public void addFavourite(Song song) {

        if (!isFavourite(song)) {

            favouriteSongs.add(song);

            saveFavourites();
        }
    }

    // Remove favourite song
    public void removeFavourite(Song song) {

        favouriteSongs.removeIf(favourite ->
            favourite.getSongName().equalsIgnoreCase(song.getSongName())
            &&
            favourite.getArtistName().equalsIgnoreCase(song.getArtistName())
        );

        saveFavourites();
    }

    // Check whether song is favourite
    public boolean isFavourite(Song song) {

        for (Song favourite : favouriteSongs) {

            if (favourite.getSongName().equalsIgnoreCase(song.getSongName())
                &&
                favourite.getArtistName().equalsIgnoreCase(song.getArtistName())) {

                return true;
            }
        }

        return false;
    }

    // Get all favourite songs
    public List<Song> getFavouriteSongs() {

        return new ArrayList<>(favouriteSongs);
    }

    // Save favourites into file
    private void saveFavourites() {

        try (BufferedWriter writer =
                Files.newBufferedWriter(filePath)) {

            for (Song song : favouriteSongs) {

                writer.write(
                    song.getSongName() + "|"
                    + song.getArtistName() + "|"
                    + song.getMood() + "|"
                    + song.getGenre() + "|"
                    + song.getDuration()
                );

                writer.newLine();
            }

        } catch (IOException e) {

            System.out.println(
                "Error saving favourites: " + e.getMessage()
            );
        }
    }

    // Load favourites from file
    private void loadFavourites() {

        if (!Files.exists(filePath)) {
            return;
        }

        try (BufferedReader reader =
                Files.newBufferedReader(filePath)) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length == 5) {

                    Song song = new Song(
                        data[0],
                        data[1],
                        data[2],
                        data[3],
                        Integer.parseInt(data[4])
                    );

                    favouriteSongs.add(song);
                }
            }

        } catch (IOException | NumberFormatException e) {

            System.out.println(
                "Error loading favourites: " + e.getMessage()
            );
        }
    }
}
