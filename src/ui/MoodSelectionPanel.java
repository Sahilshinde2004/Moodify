
package ui;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import model.Mood;
import model.Song;

import service.RecommendationService;
import service.FavouriteService;
import service.HistoryService;

public class MoodSelectionPanel extends JPanel {

    private Mood selectedMood;
    private RecommendationService recommendationService;
    private FavouriteService favouriteService;
    private HistoryService historyService;
    private DashboardFrame dashboard;

    public MoodSelectionPanel(
            RecommendationService recommendationService,
            FavouriteService favouriteService,
            HistoryService historyService,
            DashboardFrame dashboard) {

        this.recommendationService = recommendationService;
        this.favouriteService = favouriteService;
        this.historyService = historyService;
        this.dashboard = dashboard;

        setLayout(new GridLayout(2, 3, 15, 15));
        setBackground(new Color(25, 20, 45));

        addMoodButton("HAPPY", Mood.HAPPY);
        addMoodButton("SAD", Mood.SAD);
        addMoodButton("ENERGETIC", Mood.ENERGETIC);
        addMoodButton("CALM", Mood.CALM);
        addMoodButton("ROMANTIC", Mood.ROMANTIC);
    }

    private void addMoodButton(String text, Mood mood) {

        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(new Color(110, 65, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);

        button.addActionListener(e -> {

            selectedMood = mood;

            List<Song> recommendedSongs =
                recommendationService.recommendSongs(selectedMood);

            RecommendationFrame recommendationFrame =
                new RecommendationFrame(
                    selectedMood,
                    recommendedSongs,
                    favouriteService,
                    historyService,
                    dashboard
                );

            recommendationFrame.setVisible(true);
        });

        add(button);
    }

    public Mood getSelectedMood() {
        return selectedMood;
    }
}
