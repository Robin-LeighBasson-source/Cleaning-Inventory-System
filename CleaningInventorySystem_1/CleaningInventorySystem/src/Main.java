import ui.LoginFrame;
import ui.SplashScreen;
import ui.components.AppDialogs;

import javax.swing.*;

/**
 * Application entry point.
 *
 * Order of operations:
 *   1. Apply the system look and feel.
 *   2. Install a global handler so any unexpected exception shows a
 *      friendly branded dialog instead of silently dying or dumping a
 *      raw stack trace to the console.
 *   3. Show a short branded splash screen while the database connection
 *      is checked, then hand off to the login screen.
 */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to the default cross-platform look and feel.
        }

        Thread.setDefaultUncaughtExceptionHandler((thread, ex) -> {
            ex.printStackTrace();
            SwingUtilities.invokeLater(() -> AppDialogs.error(null, "Unexpected Error",
                    "Something went wrong: " + ex.getMessage()
                            + "\n\nThe application will try to continue running."));
        });

        SwingUtilities.invokeLater(Main::startWithSplash);
    }

    private static void startWithSplash() {
        SplashScreen splash = new SplashScreen();
        splash.setVisible(true);

        // Using a tiny background worker so the splash actually paints
        // before we do the (fast, but non-zero) DB reachability check.
        SwingWorker<Void, String> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                publish("Connecting to database...");
                boolean ok = dao.DBConnection.testConnection();
                try { Thread.sleep(350); } catch (InterruptedException ignored) { }
                publish(ok ? "Database connected." : "Database unreachable - continuing anyway.");
                try { Thread.sleep(350); } catch (InterruptedException ignored) { }
                publish("Loading interface...");
                try { Thread.sleep(250); } catch (InterruptedException ignored) { }
                return null;
            }

            @Override
            protected void process(java.util.List<String> chunks) {
                String latest = chunks.get(chunks.size() - 1);
                int percent = latest.startsWith("Connecting") ? 30
                        : latest.startsWith("Loading") ? 90 : 60;
                splash.updateStatus(latest, percent);
            }

            @Override
            protected void done() {
                splash.updateStatus("Ready.", 100);
                Timer closeTimer = new Timer(200, e -> {
                    splash.dispose();
                    new LoginFrame().setVisible(true);
                });
                closeTimer.setRepeats(false);
                closeTimer.start();
            }
        };
        worker.execute();
    }
}
