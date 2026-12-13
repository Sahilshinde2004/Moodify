package com.moodify.ui;

import com.moodify.audio.PreviewAudioPlayer;
import com.moodify.dao.MusicDao;
import com.moodify.dao.DemoMusicRepository;
import com.moodify.dao.MusicRepository;
import com.moodify.model.ListeningEntry;
import com.moodify.model.Mood;
import com.moodify.model.Song;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public final class MoodifyFrame extends JFrame {
    private final MusicRepository musicRepository;
    private final boolean demoMode;
    private final PreviewAudioPlayer previewAudioPlayer = new PreviewAudioPlayer();
    private final JComboBox<Mood> moodSelector = new JComboBox<>();
    private final DefaultListModel<Song> songListModel = new DefaultListModel<>();
    private final JList<Song> songList = new JList<>(songListModel);
    private final JButton recommendButton = new JButton("Get recommendations");
    private final JButton favoriteButton = new JButton("Save favourite");
    private final JButton listenedButton = new JButton("Mark as listened");
    private final JButton playAudioButton = new JButton("Play audio preview");
    private final JButton stopAudioButton = new JButton("Stop audio");
    private final JButton favoritesButton = new JButton("View favourites");
    private final JButton historyButton = new JButton("View listening history");
    private final JLabel statusLabel = new JLabel("Connecting to the Moodify database...");
    private boolean busy;

    public MoodifyFrame() {
        this(false);
    }

    public MoodifyFrame(boolean demoMode) {
        super("Moodify - Mood-Based Music Recommendations");
        this.demoMode = demoMode;
        this.musicRepository = demoMode ? new DemoMusicRepository() : new MusicDao();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(620, 420));
        setSize(760, 520);
        setLocationRelativeTo(null);
        buildInterface();
        updateControls();
        loadMoods();
    }

    private void buildInterface() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 12, 16));

        JPanel header = new JPanel(new BorderLayout(0, 6));
        JLabel heading = new JLabel("Find music for your mood");
        heading.setFont(heading.getFont().deriveFont(22f));
        header.add(heading, BorderLayout.NORTH);
        if (demoMode) {
            JLabel demoBanner = new JLabel("DEMO MODE - sample data only; changes are temporary");
            demoBanner.setFont(demoBanner.getFont().deriveFont(12f));
            header.add(demoBanner, BorderLayout.SOUTH);
        }
        root.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        JPanel moodControls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        moodControls.add(new JLabel("Choose a mood:"));
        moodControls.add(moodSelector);
        moodControls.add(recommendButton);
        center.add(moodControls, BorderLayout.NORTH);

        songList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        songList.setVisibleRowCount(10);
        songList.addListSelectionListener(event -> updateControls());
        JScrollPane songScrollPane = new JScrollPane(songList);
        songScrollPane.setBorder(BorderFactory.createTitledBorder("Songs"));
        center.add(songScrollPane, BorderLayout.CENTER);

        JPanel songActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        songActions.add(favoriteButton);
        songActions.add(listenedButton);
        songActions.add(playAudioButton);
        songActions.add(stopAudioButton);
        center.add(songActions, BorderLayout.SOUTH);
        root.add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(8, 8));
        JPanel libraryActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        libraryActions.add(favoritesButton);
        libraryActions.add(historyButton);
        footer.add(libraryActions, BorderLayout.NORTH);
        footer.add(statusLabel, BorderLayout.SOUTH);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        recommendButton.addActionListener(event -> loadRecommendations());
        favoriteButton.addActionListener(event -> saveFavorite());
        listenedButton.addActionListener(event -> recordListening());
        playAudioButton.addActionListener(event -> playAudioPreview());
        stopAudioButton.addActionListener(event -> {
            previewAudioPlayer.stop();
            statusLabel.setText("Audio stopped.");
        });
        favoritesButton.addActionListener(event -> loadFavorites());
        historyButton.addActionListener(event -> loadHistory());
    }

    private void loadMoods() {
        runInBackground(musicRepository::findMoods, moods -> {
            DefaultComboBoxModel<Mood> model = new DefaultComboBoxModel<>();
            for (Mood mood : moods) {
                model.addElement(mood);
            }
            moodSelector.setModel(model);
            if (moods.isEmpty()) {
                statusLabel.setText("No moods found. Run database/schema.sql in MySQL Workbench.");
            } else {
                statusLabel.setText("Choose a mood to get recommendations.");
                javax.swing.SwingUtilities.invokeLater(this::loadRecommendations);
            }
        }, "Loading moods...");
    }

    private void loadRecommendations() {
        Mood mood = (Mood) moodSelector.getSelectedItem();
        if (mood == null) {
            return;
        }
        runInBackground(() -> musicRepository.findRecommendations(mood), songs -> {
            showSongs(songs);
            statusLabel.setText(songs.isEmpty()
                    ? "No songs are assigned to " + mood.name() + " yet."
                    : songs.size() + " recommendation(s) for " + mood.name() + ".");
        }, "Finding songs for your mood...");
    }

    private void loadFavorites() {
        runInBackground(musicRepository::findFavorites, songs -> {
            showSongs(songs);
            statusLabel.setText(songs.isEmpty()
                    ? "You have no saved favourites yet."
                    : "Showing " + songs.size() + " favourite(s).");
        }, "Loading favourites...");
    }

    private void loadHistory() {
        runInBackground(musicRepository::findListeningHistory, this::showHistory, "Loading listening history...");
    }

    private void saveFavorite() {
        Song song = songList.getSelectedValue();
        if (song == null) {
            return;
        }
        runInBackground(() -> musicRepository.saveFavorite(song), saved -> {
            statusLabel.setText(saved ? "Favourite saved." : "This song is already a favourite.");
        }, "Saving favourite...");
    }

    private void recordListening() {
        Song song = songList.getSelectedValue();
        Mood mood = (Mood) moodSelector.getSelectedItem();
        if (song == null || mood == null) {
            return;
        }
        runInBackground(() -> {
            if (mood == null) {
                musicRepository.recordListening(song);
            } else {
                musicRepository.recordListening(song, mood);
            }
            return null;
        }, ignored -> statusLabel.setText("Listening history saved."), "Saving listening history...");
    }

    private void playAudioPreview() {
        Song song = songList.getSelectedValue();
        if (song == null || !demoMode) {
            return;
        }

        busy = true;
        statusLabel.setText("Loading audio preview...");
        updateControls();
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws IOException, UnsupportedAudioFileException,
                    LineUnavailableException {
                previewAudioPlayer.play(song);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    statusLabel.setText("Playing: " + song.title());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showAudioError("Audio playback was interrupted.");
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    String message = cause.getMessage() == null ? cause.toString() : cause.getMessage();
                    showAudioError(message);
                } finally {
                    busy = false;
                    updateControls();
                }
            }
        }.execute();
    }

    private void showSongs(List<Song> songs) {
        songListModel.clear();
        for (Song song : songs) {
            songListModel.addElement(song);
        }
    }

    private void showHistory(List<ListeningEntry> entries) {
        JTextArea historyText = new JTextArea(14, 58);
        historyText.setEditable(false);
        historyText.setLineWrap(true);
        historyText.setWrapStyleWord(true);
        if (entries.isEmpty()) {
            historyText.setText("No listening history yet.");
        } else {
            for (ListeningEntry entry : entries) {
                historyText.append(entry + System.lineSeparator());
            }
        }
        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(historyText),
                "Recent Listening History",
                JOptionPane.INFORMATION_MESSAGE);
        statusLabel.setText("Showing " + entries.size() + " recent history item(s).");
    }

    private <T> void runInBackground(
            Callable<T> operation,
            Consumer<T> onSuccess,
            String busyMessage) {
        busy = true;
        statusLabel.setText(busyMessage);
        updateControls();

        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return operation.call();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showDatabaseError("The operation was interrupted.");
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    String message = cause.getMessage() == null ? cause.toString() : cause.getMessage();
                    showDatabaseError(message);
                } finally {
                    busy = false;
                    updateControls();
                }
            }
        }.execute();
    }

    private void showDatabaseError(String message) {
        statusLabel.setText("Database operation failed.");
        JOptionPane.showMessageDialog(
                this,
                message,
                "Moodify Database Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private void showAudioError(String message) {
        statusLabel.setText("Audio playback failed.");
        JOptionPane.showMessageDialog(
                this,
                message,
                "Moodify Audio Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private void updateControls() {
        boolean hasMoods = moodSelector.getItemCount() > 0;
        boolean hasSelectedSong = songList.getSelectedValue() != null;
        moodSelector.setEnabled(!busy && hasMoods);
        recommendButton.setEnabled(!busy && hasMoods);
        favoritesButton.setEnabled(!busy);
        historyButton.setEnabled(!busy);
        favoriteButton.setEnabled(!busy && hasSelectedSong);
        listenedButton.setEnabled(!busy && hasSelectedSong);
        playAudioButton.setEnabled(!busy && demoMode && hasSelectedSong);
        stopAudioButton.setEnabled(!busy && demoMode);
    }
}
