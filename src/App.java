
import javax.swing.SwingUtilities;

import ui.WelcomeFrame;
import data.SongData;

import service.RecommendationService;
import service.FavouriteService;
import service.HistoryService;

public class App {

    public static void main(String[] args) {

        RecommendationService recommendationService =
                new RecommendationService();

        SongData.getSongs().forEach(
                recommendationService::addSong
        );

        FavouriteService favouriteService =
                new FavouriteService();

        HistoryService historyService =
                new HistoryService();

        SwingUtilities.invokeLater(() -> {

            WelcomeFrame welcome =
                    new WelcomeFrame(
                        recommendationService,
                        favouriteService,
                        historyService
                    );

            welcome.setVisible(true);
        });
    }
}
