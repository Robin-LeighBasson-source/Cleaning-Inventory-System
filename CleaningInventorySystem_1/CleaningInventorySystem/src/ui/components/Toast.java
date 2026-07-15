package ui.components;

import javax.swing.*;
import java.awt.*;

/**
 * A small, non-blocking "snackbar" notification that slides up from the
 * bottom-right of the active window and fades away on its own - used for
 * quick confirmations (e.g. "Material saved", "Exported successfully")
 * that don't need the user to click OK to continue working.
 */
public final class Toast {

    private Toast() { }

    public static void show(Window owner, String message, Color accent) {
        if (owner == null) return;

        JWindow window = new JWindow(owner);
        window.setBackground(new Color(0, 0, 0, 0));

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Theme.PRIMARY_DARK);
        content.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel dot = new JLabel("\u25CF");
        dot.setForeground(accent);
        dot.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        JLabel label = new JLabel(message);
        label.setForeground(Color.WHITE);
        label.setFont(Theme.FONT_SUBHEAD);

        JPanel inner = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        inner.setOpaque(false);
        inner.add(dot);
        inner.add(label);
        content.add(inner, BorderLayout.CENTER);

        window.setContentPane(roundedWrapper(content));
        window.pack();

        Rectangle ownerBounds = owner.getBounds();
        int x = ownerBounds.x + ownerBounds.width - window.getWidth() - 30;
        int yFinal = ownerBounds.y + ownerBounds.height - window.getHeight() - 30;
        int yStart = yFinal + 30;

        window.setLocation(x, yStart);
        window.setOpacity(0f);
        window.setVisible(true);

        Timer fadeIn = new Timer(15, null);
        final float[] opacity = {0f};
        final int[] yPos = {yStart};
        fadeIn.addActionListener(e -> {
            opacity[0] += 0.08f;
            yPos[0] -= 2;
            if (opacity[0] >= 1f) {
                opacity[0] = 1f;
                fadeIn.stop();
                scheduleFadeOut(window);
            }
            window.setOpacity(Math.min(1f, opacity[0]));
            window.setLocation(x, Math.max(yFinal, yPos[0]));
        });
        fadeIn.start();
    }

    private static void scheduleFadeOut(JWindow window) {
        Timer delay = new Timer(1800, e -> {
            Timer fadeOut = new Timer(20, null);
            final float[] opacity = {1f};
            fadeOut.addActionListener(ev -> {
                opacity[0] -= 0.08f;
                if (opacity[0] <= 0f) {
                    fadeOut.stop();
                    window.dispose();
                } else {
                    window.setOpacity(opacity[0]);
                }
            });
            fadeOut.start();
        });
        delay.setRepeats(false);
        delay.start();
    }

    private static JPanel roundedWrapper(JPanel inner) {
        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.PRIMARY_DARK);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        wrapper.setOpaque(false);
        wrapper.add(inner, BorderLayout.CENTER);
        inner.setOpaque(false);
        return wrapper;
    }
}
