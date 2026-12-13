package com.moodify;

import com.moodify.database.DatabaseConnection;
import com.moodify.ui.MoodifyFrame;
import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

import java.awt.GraphicsEnvironment;
import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.SwingUtilities;

public final class MoodifyApp {
    private MoodifyApp() {
    }

    public static void main(String[] args) throws SQLException {
        if (args.length > 1
                || (args.length == 1
                && !"--check-db".equals(args[0])
                && !"--demo".equals(args[0]))) {
            throw new IllegalArgumentException("Supported arguments: --demo or --check-db.");
        }
        if (args.length > 0 && "--check-db".equals(args[0])) {
            try {
                try (Connection connection = DatabaseConnection.getConnection()) {
                    System.out.println("Connected to database: " + connection.getCatalog());
                }
            } finally {
                AbandonedConnectionCleanupThread.checkedShutdown();
            }
            return;
        }

        if (GraphicsEnvironment.isHeadless()) {
            throw new IllegalStateException("Moodify requires a graphical desktop to show its Swing interface.");
        }
        boolean demoMode = args.length == 1 && "--demo".equals(args[0]);
        SwingUtilities.invokeLater(() -> new MoodifyFrame(demoMode).setVisible(true));
    }
}
