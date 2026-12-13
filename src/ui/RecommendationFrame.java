
package ui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

import model.Song;
import model.Mood;

import data.SongData;

import service.FavouriteService;
import service.HistoryService;

import utility.AudioPlayer;

public class RecommendationFrame extends JFrame {

    private JPanel songPanel;
    private JTextField searchField;

    private List<Song> allSongs;

    private FavouriteService favouriteService;
    private HistoryService historyService;

    private AudioPlayer audioPlayer = new AudioPlayer();

    public RecommendationFrame(
            Mood mood,
            List<Song> songs,
            FavouriteService favouriteService,
            HistoryService historyService,
            DashboardFrame dashboard) {

        this.favouriteService = favouriteService;
        this.historyService = historyService;

        setTitle("Moodify - Your Recommendations");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        allSongs = SongData.getSongs();

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(25, 20, 45));

        // Heading
        JLabel heading = new JLabel(
                "Music for your " + mood.name() + " mood");

        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(Color.WHITE);
        heading.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 15, 20));

        // Search
        searchField = new JTextField(20);
        searchField.setFont(new Font("Arial", Font.PLAIN, 16));

        JButton searchButton = new JButton("SEARCH");
        searchButton.setBackground(new Color(145, 85, 230));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);

        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.setBackground(new Color(25, 20, 45));

        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(25, 20, 45));

        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.CENTER);

        JButton backButton = new JButton("Back to Dashboard");
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            dispose();
            dashboard.setVisible(true);
            dashboard.toFront();
        });
        JPanel navigationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        navigationPanel.setBackground(new Color(25, 20, 45));
        navigationPanel.add(backButton);
        topPanel.add(navigationPanel, BorderLayout.SOUTH);

        // Song panel
        songPanel = new JPanel();
        songPanel.setLayout(
                new BoxLayout(songPanel, BoxLayout.Y_AXIS));
        songPanel.setBackground(new Color(25, 20, 45));

        displaySongs(songs);

        JScrollPane scrollPane = new JScrollPane(songPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(
                new Color(25, 20, 45));

        searchButton.addActionListener(e -> searchSongs());
        searchField.addActionListener(e -> searchSongs());

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);
    }

    // Search songs by title or artist
    private void searchSongs() {

        String query = searchField.getText()
                .trim()
                .toLowerCase();

        List<Song> results = new ArrayList<>();

        for (Song song : allSongs) {

            if (song.getSongName().toLowerCase().contains(query)
                    || song.getArtistName().toLowerCase().contains(query)) {

                results.add(song);
            }
        }

        displaySongs(results);
    }

    // Display songs
    private void displaySongs(List<Song> songs) {

        songPanel.removeAll();

        if (songs.isEmpty()) {

            JLabel message = new JLabel("No songs found!");
            message.setForeground(Color.WHITE);
            message.setFont(new Font("Arial", Font.BOLD, 20));

            songPanel.add(message);

        } else {

            for (Song song : songs) {

                JPanel card = new JPanel(new BorderLayout());
                card.setBackground(new Color(55, 43, 80));

                card.setBorder(
                        BorderFactory.createEmptyBorder(
                                15, 20, 15, 20));

                // Song details
                JPanel details = new JPanel();
                details.setLayout(
                        new BoxLayout(details, BoxLayout.Y_AXIS));
                details.setBackground(new Color(55, 43, 80));

                JLabel songName = new JLabel(song.getSongName());
                songName.setFont(
                        new Font("Arial", Font.BOLD, 19));
                songName.setForeground(Color.WHITE);

                JLabel artistName = new JLabel(
                        song.getArtistName() + " | " + song.getGenre());
                artistName.setFont(
                        new Font("Arial", Font.PLAIN, 14));
                artistName.setForeground(
                        new Color(190, 175, 220));

                details.add(songName);
                details.add(
                        Box.createRigidArea(new Dimension(0, 7)));
                details.add(artistName);

                // Duration
                JLabel duration = new JLabel(
                        song.getDuration() / 60 + " min");
                duration.setForeground(Color.WHITE);

                // Play button
                JButton playButton = new JButton("Play");
                playButton.setBackground(new Color(40, 150, 100));
                playButton.setForeground(Color.WHITE);
                playButton.setFocusPainted(false);

                playButton.addActionListener(e -> {

                    String audioPath = getAudioFilePath(song);

                    if (audioPath == null) {

                        JOptionPane.showMessageDialog(
                                this,
                                "Audio file not configured!");

                        return;
                    }

                    try {

                        audioPlayer.playAudio(audioPath);

                        historyService.addToHistory(song);

                    } catch (Exception ex) {

                        JOptionPane.showMessageDialog(
                                this,
                                "Unable to play audio: "
                                        + ex.getMessage());
                    }
                });

                // Stop button
                JButton stopButton = new JButton("Stop");
                stopButton.setBackground(new Color(180, 55, 75));
                stopButton.setForeground(Color.WHITE);
                stopButton.setFocusPainted(false);

                stopButton.addActionListener(e ->
                        audioPlayer.stopAudio());

                // Add to history button
                JButton historyButton = new JButton("Add to History");
                historyButton.setFont(
                        new Font("Arial", Font.PLAIN, 11));
                historyButton.setBackground(
                        new Color(110, 65, 180));
                historyButton.setForeground(Color.WHITE);
                historyButton.setFocusPainted(false);

                historyButton.addActionListener(e -> {

                    historyService.addToHistory(song);

                    JOptionPane.showMessageDialog(
                            this,
                            song.getSongName()
                                    + " added to Listening History!");
                });

                // Favourite star
                JButton favouriteButton = new JButton();

                updateFavouriteButton(favouriteButton, song);

                favouriteButton.addActionListener(e -> {

                    if (favouriteService.isFavourite(song)) {

                        favouriteService.removeFavourite(song);

                    } else {

                        favouriteService.addFavourite(song);
                    }

                    updateFavouriteButton(favouriteButton, song);
                });

                // Right panel
                JPanel rightPanel = new JPanel(
                        new FlowLayout(FlowLayout.RIGHT, 8, 0));
                rightPanel.setBackground(new Color(55, 43, 80));

                rightPanel.add(duration);
                rightPanel.add(playButton);
                rightPanel.add(stopButton);
                rightPanel.add(historyButton);
                rightPanel.add(favouriteButton);

                card.add(details, BorderLayout.CENTER);
                card.add(rightPanel, BorderLayout.EAST);

                card.setMaximumSize(
                        new Dimension(Integer.MAX_VALUE, 85));

                songPanel.add(card);
                songPanel.add(
                        Box.createRigidArea(new Dimension(0, 12)));
            }
        }

        songPanel.revalidate();
        songPanel.repaint();
    }

    // Update favourite star
    private void updateFavouriteButton(
            JButton button, Song song) {

        if (favouriteService.isFavourite(song)) {

            button.setText("\u2605");
            button.setForeground(Color.YELLOW);

        } else {

            button.setText("\u2606");
            button.setForeground(Color.WHITE);
        }

        button.setFont(
                new Font("Segoe UI Symbol", Font.PLAIN, 30));

        button.setPreferredSize(new Dimension(45, 45));
        button.setMinimumSize(new Dimension(45, 45));

        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setFocusPainted(false);
        button.setBorder(null);

        button.setMargin(new Insets(0, 0, 0, 0));
        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));
    }

    // Get audio file path for each song
    private String getAudioFilePath(Song song) {

        String songName = song.getSongName();

        switch (songName) {

            case "Ilahi":
                return "music/ilahi.wav";

            case "Love You Zindagi":
                return "music/love_you_zindagi.wav";

            case "Uptown Funk":
                return "music/uptown_funk.wav";

            case "Channa Mereya":
                return "music/channa_mereya.wav";

            case "Agar Tum Saath Ho":
                return "music/agar_tum_saath_ho.wav";

            case "Someone Like You":
                return "music/someone_like_you.wav";

            case "Zinda":
                return "music/zinda.wav";

            case "Believer":
                return "music/believer.wav";

            case "Hall of Fame":
                return "music/hall_of_fame.wav";

            case "Kun Faya Kun":
                return "music/kun_faya_kun.wav";

            case "Perfect":
                return "music/perfect.wav";

            case "Photograph":
                return "music/photograph.wav";

            case "Tum Hi Ho":
                return "music/tum_hi_ho.wav";

            case "Raataan Lambiyan":
                return "music/raataan_lambiyan.wav";

            case "Perfect Duet":
                return "music/perfect_duet.wav";

            default:
                return null;
        }
    }

    // Stop playback when recommendation window closes
    @Override
    public void dispose() {
        audioPlayer.stopAudio();
        super.dispose();
    }
}
