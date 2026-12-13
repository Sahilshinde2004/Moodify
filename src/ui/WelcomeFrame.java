
package ui;

import javax.swing.*;
import java.awt.*;

import service.RecommendationService;
import service.FavouriteService;
import service.HistoryService;

public class WelcomeFrame extends JFrame {

    public WelcomeFrame(
            RecommendationService recommendationService,
            FavouriteService favouriteService,
            HistoryService historyService) {

        setTitle("Moodify - Music For Your Mood");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(
            new BoxLayout(panel, BoxLayout.Y_AXIS)
        );
        panel.setBackground(new Color(25, 20, 45));

        JLabel title = new JLabel("MOODIFY");
        title.setFont(new Font("Arial", Font.BOLD, 45));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
            "Music that matches your mood"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitle.setForeground(new Color(190, 175, 220));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton startButton = new JButton("GET STARTED");
        startButton.setFont(new Font("Arial", Font.BOLD, 16));
        startButton.setBackground(new Color(145, 85, 230));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        startButton.addActionListener(e -> {

            DashboardFrame dashboard =
                new DashboardFrame(
                    recommendationService,
                    favouriteService,
                    historyService
                );

            dashboard.setVisible(true);
            this.dispose();
        });

        panel.add(Box.createVerticalGlue());
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(subtitle);
        panel.add(Box.createRigidArea(new Dimension(0, 40)));
        panel.add(startButton);
        panel.add(Box.createVerticalGlue());

        add(panel);
    }
}
