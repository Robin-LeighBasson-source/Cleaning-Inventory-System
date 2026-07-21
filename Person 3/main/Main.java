import ui.LoginFrame;
import ui.SplashScreen;
import ui.components.AppDialogs;

import javax.swing.*;
import java.awt.*;

/**
 * Application entry point.
 *
 * Order of operations:
 *   1. Apply a consistent, contrast-safe look and feel.
 *   2. Install a global handler so any unexpected exception shows a
 *      friendly branded dialog instead of silently dying or dumping a
 *      raw stack trace to the console.
 *   3. Show a short branded splash screen while the database connection
 *      is checked, then hand off to the login screen.
 */
public class Main {
    public static void main(String[] args) {
        applyLookAndFeel();

        Thread.setDefaultUncaughtExceptionHandler((thread, ex) -> {
            ex.printStackTrace();
            SwingUtilities.invokeLater(() -> AppDialogs.error(null, "Unexpected Error",
                    "Something went wrong: " + ex.getMessage()
                            + "\n\nThe application will try to continue running."));
        });

        SwingUtilities.invokeLater(Main::startWithSplash);
    }

    /**
     * Uses Nimbus as the base look-and-feel instead of the native/system
     * one. The native L&F on some Windows/Linux themes renders custom
     * foreground colours on JButton/JComboBox with poor contrast (light
     * text on light backgrounds), which is invisible depending on the
     * user's OS theme. Nimbus honours explicit colours predictably across
     * every platform, and we then pin a handful of defaults explicitly so
     * every label, button and menu reads clearly regardless of OS theme.
     */
    private static void applyLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Nimbus not available - fall through to defaults below.
        }

        Color textDark = new Color(0x0F172A);
        UIManager.put("Label.foreground", textDark);
        UIManager.put("Button.foreground", textDark);
        UIManager.put("ComboBox.foreground", textDark);
        UIManager.put("TextField.foreground", textDark);
        UIManager.put("TextArea.foreground", textDark);
        UIManager.put("Table.foreground", textDark);
        UIManager.put("CheckBox.foreground", textDark);
        UIManager.put("OptionPane.messageForeground", textDark);
        UIManager.put("control", new Color(0xF3F6F6));
        UIManager.put("nimbusBase", new Color(0x0F766E));
        UIManager.put("nimbusFocus", new Color(0x0D9488));
        UIManager.put("text", textDark);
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
