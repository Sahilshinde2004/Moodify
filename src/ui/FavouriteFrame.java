
package ui;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import model.Song;
import service.FavouriteService;

public class FavouriteFrame extends JFrame {

    private JPanel songPanel;
    private FavouriteService favouriteService;

    public FavouriteFrame(FavouriteService favouriteService, DashboardFrame dashboard) {

        this.favouriteService = favouriteService;

        setTitle("Moodify - My Favourites");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(25, 20, 45));

        JLabel heading = new JLabel("  MY FAVOURITES");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(Color.WHITE);
        heading.setBorder(
            BorderFactory.createEmptyBorder(20, 10, 20, 10)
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

        songPanel = new JPanel();
        songPanel.setLayout(
            new BoxLayout(songPanel, BoxLayout.Y_AXIS)
        );
        songPanel.setBackground(new Color(25, 20, 45));

        JScrollPane scrollPane = new JScrollPane(songPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(
            new Color(25, 20, 45)
        );

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);

        displayFavourites();
    }

    private void displayFavourites() {

        songPanel.removeAll();

        List<Song> songs = favouriteService.getFavouriteSongs();

        if (songs.isEmpty()) {

            JLabel emptyMessage = new JLabel(
                "You haven't added any favourite songs yet!"
            );

            emptyMessage.setFont(
                new Font("Arial", Font.PLAIN, 18)
            );
            emptyMessage.setForeground(Color.WHITE);

            songPanel.add(emptyMessage);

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

                JButton removeButton = new JButton("Remove");
                removeButton.setBackground(
                    new Color(180, 55, 75)
                );
                removeButton.setForeground(Color.WHITE);
                removeButton.setFocusPainted(false);

                removeButton.addActionListener(e -> {

                    favouriteService.removeFavourite(song);

                    displayFavourites();
                });

                JPanel rightPanel = new JPanel(
                    new FlowLayout(FlowLayout.RIGHT)
                );
                rightPanel.setBackground(new Color(55, 43, 80));

                rightPanel.add(duration);
                rightPanel.add(removeButton);

                card.add(details, BorderLayout.CENTER);
                card.add(rightPanel, BorderLayout.EAST);

                card.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 85)
                );

                songPanel.add(card);
                songPanel.add(
                    Box.createRigidArea(new Dimension(0, 12))
                );
            }
        }

        songPanel.revalidate();
        songPanel.repaint();
    }
}
