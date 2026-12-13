
package ui;

import javax.swing.*;
import java.awt.*;

import service.RecommendationService;
import service.FavouriteService;
import service.HistoryService;

import model.Song;

public class DashboardFrame extends JFrame {

    public DashboardFrame(
            RecommendationService recommendationService,
            FavouriteService favouriteService,
            HistoryService historyService) {

        setTitle("Moodify - Dashboard");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(25, 20, 45));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(25, 20, 45));
        headerPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        JLabel heading = new JLabel("MOODIFY");
        heading.setFont(new Font("Arial", Font.BOLD, 30));
        heading.setForeground(Color.WHITE);

        JButton backButton = new JButton("Back to Welcome");
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new WelcomeFrame(
                recommendationService,
                favouriteService,
                historyService
            ).setVisible(true);
            dispose();
        });

        JPanel headerStart = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        headerStart.setBackground(new Color(25, 20, 45));
        headerStart.add(backButton);
        headerStart.add(heading);

        // My Favourites button
        JButton favouritesButton = new JButton("My Favourites");
        favouritesButton.setFont(
            new Font("Arial", Font.BOLD, 14)
        );
        favouritesButton.setBackground(new Color(145, 85, 230));
        favouritesButton.setForeground(Color.WHITE);
        favouritesButton.setFocusPainted(false);

        favouritesButton.addActionListener(e -> {
            FavouriteFrame favouriteFrame =
                new FavouriteFrame(favouriteService, this);

            favouriteFrame.setVisible(true);
        });

        // Listening History button
        JButton historyButton = new JButton("Listening History");
        historyButton.setFont(
            new Font("Arial", Font.BOLD, 14)
        );
        historyButton.setBackground(new Color(110, 65, 180));
        historyButton.setForeground(Color.WHITE);
        historyButton.setFocusPainted(false);

        historyButton.addActionListener(e -> {
            HistoryFrame historyFrame =
                new HistoryFrame(historyService, this);

            historyFrame.setVisible(true);
        });

        JPanel headerButtons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );
        headerButtons.setBackground(new Color(25, 20, 45));

        headerButtons.add(favouritesButton);
        headerButtons.add(historyButton);

        headerPanel.add(headerStart, BorderLayout.WEST);
        headerPanel.add(headerButtons, BorderLayout.EAST);

        // Mood selection
        JLabel subtitle = new JLabel(
            "How are you feeling today?"
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 22));
        subtitle.setForeground(Color.WHITE);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);

        MoodSelectionPanel moodPanel =
            new MoodSelectionPanel(
                recommendationService,
                favouriteService,
                historyService,
                this
            );

        moodPanel.setBorder(
            BorderFactory.createEmptyBorder(30, 40, 40, 40)
        );

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(25, 20, 45));

        centerPanel.add(subtitle, BorderLayout.NORTH);
        centerPanel.add(moodPanel, BorderLayout.CENTER);

        // Surprise Me button
        JButton randomButton = new JButton("Surprise Me!");
        randomButton.setFont(
            new Font("Arial", Font.BOLD, 16)
        );
        randomButton.setBackground(new Color(220, 125, 65));
        randomButton.setForeground(Color.WHITE);
        randomButton.setFocusPainted(false);

        randomButton.addActionListener(e -> {

            Song randomSong =
                recommendationService.getRandomSong();

            if (randomSong == null) {

                JOptionPane.showMessageDialog(
                    this,
                    "No songs available!"
                );

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Your random recommendation:\n\n"
                    + randomSong.getSongName()
                    + "\nArtist: " + randomSong.getArtistName()
                    + "\nGenre: " + randomSong.getGenre()
                );
            }
        });

        JPanel randomPanel = new JPanel();
        randomPanel.setBackground(new Color(25, 20, 45));
        randomPanel.setBorder(
            BorderFactory.createEmptyBorder(5, 0, 15, 0)
        );
        randomPanel.add(randomButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(randomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }
}
