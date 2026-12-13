
package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import model.Song;

public class HistoryService {

    private List<Song> history;

    private final Path filePath = Paths.get("history.txt");

    public HistoryService() {

        history = new ArrayList<>();

        loadHistory();
    }

    // Add song to history
    public void addToHistory(Song song) {

        history.add(song);

        saveHistory();
    }

    // Get newest songs first
    public List<Song> getHistory() {

        List<Song> recentHistory = new ArrayList<>(history);

        Collections.reverse(recentHistory);

        return recentHistory;
    }

    // Clear history
    public void clearHistory() {

        history.clear();

        saveHistory();
    }

    // Save history into file
    private void saveHistory() {

        try (BufferedWriter writer =
                Files.newBufferedWriter(filePath)) {

            for (Song song : history) {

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
                "Error saving history: " + e.getMessage()
            );
        }
    }

    // Load history from file
    private void loadHistory() {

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

                    history.add(song);
                }
            }

        } catch (IOException | NumberFormatException e) {

            System.out.println(
                "Error loading history: " + e.getMessage()
            );
        }
    }
}
