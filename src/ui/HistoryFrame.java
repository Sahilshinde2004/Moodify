
package ui;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import model.Song;
import service.HistoryService;

public class HistoryFrame extends JFrame {

    private JPanel historyPanel;
    private HistoryService historyService;

    public HistoryFrame(HistoryService historyService, DashboardFrame dashboard) {

        this.historyService = historyService;

        setTitle("Moodify - Listening History");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(25, 20, 45));

        JLabel heading = new JLabel("LISTENING HISTORY");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(Color.WHITE);
        heading.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JButton backButton = new JButton("Back to Dashboard");
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            dispose();
            dashboard.setVisible(true);
            dashboard.toFront();
        });
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(25, 20, 45));
        headerPanel.add(backButton, BorderLayout.WEST);
        headerPanel.add(heading, BorderLayout.CENTER);

        historyPanel = new JPanel();
        historyPanel.setLayout(
            new BoxLayout(historyPanel, BoxLayout.Y_AXIS)
        );
        historyPanel.setBackground(new Color(25, 20, 45));

        JScrollPane scrollPane = new JScrollPane(historyPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(
            new Color(25, 20, 45)
        );

        JButton clearButton = new JButton("Clear History");
        clearButton.setBackground(new Color(180, 55, 75));
        clearButton.setForeground(Color.WHITE);
        clearButton.setFocusPainted(false);

        clearButton.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to clear your listening history?",
                "Clear History",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                historyService.clearHistory();
                displayHistory();
            }
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(25, 20, 45));
        bottomPanel.add(clearButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        displayHistory();
    }

    private void displayHistory() {

        historyPanel.removeAll();

        List<Song> songs = historyService.getHistory();

        if (songs.isEmpty()) {

            JLabel message = new JLabel(
                "Your listening history is empty!"
            );

            message.setFont(new Font("Arial", Font.PLAIN, 18));
            message.setForeground(Color.WHITE);

            historyPanel.add(message);

        } else {

            for (Song song : songs) {

                JPanel card = new JPanel(new BorderLayout());
                card.setBackground(new Color(55, 43, 80));

                card.setBorder(
                    BorderFactory.createEmptyBorder(
                        15, 20, 15, 20
                    )
                );

                JPanel details = new JPanel();
                details.setLayout(
                    new BoxLayout(details, BoxLayout.Y_AXIS)
                );
                details.setBackground(new Color(55, 43, 80));

                JLabel name = new JLabel(song.getSongName());
                name.setFont(
                    new Font("Arial", Font.BOLD, 18)
                );
                name.setForeground(Color.WHITE);

                JLabel artist = new JLabel(
                    song.getArtistName() + " | " + song.getGenre()
                );
                artist.setForeground(
                    new Color(190, 175, 220)
                );

                details.add(name);
                details.add(
                    Box.createRigidArea(new Dimension(0, 7))
                );
                details.add(artist);

                JLabel duration = new JLabel(
                    song.getDuration() / 60 + " min"
                );
                duration.setForeground(Color.WHITE);

                card.add(details, BorderLayout.CENTER);
                card.add(duration, BorderLayout.EAST);

                card.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 85)
                );

                historyPanel.add(card);
                historyPanel.add(
                    Box.createRigidArea(new Dimension(0, 12))
                );
            }
        }

        historyPanel.revalidate();
        historyPanel.repaint();
    }
}
