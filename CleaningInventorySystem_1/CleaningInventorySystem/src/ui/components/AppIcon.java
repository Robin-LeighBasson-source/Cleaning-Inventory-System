package ui.components;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;

/**
 * Generates the application's window icon in code (a green rounded badge
 * with a broom glyph) so the app has a real taskbar/title-bar icon without
 * needing to ship a separate image asset.
 */
public final class AppIcon {

    private AppIcon() { }

    public static Image get() {
        return get(64);
    }

    public static Image get(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Theme.PRIMARY);
        g2.fill(new Ellipse2D.Double(0, 0, size, size));

        g2.setColor(Theme.ACCENT);
        g2.setStroke(new BasicStroke(size / 16f));
        g2.drawOval(size / 10, size / 10, size - size / 5, size - size / 5);

        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, (int) (size * 0.55)));
        FontMetrics fm = g2.getFontMetrics();
        String glyph = "\uD83E\uDDF9";
        int tx = (size - fm.stringWidth(glyph)) / 2;
        int ty = (size - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(glyph, tx, ty);

        g2.dispose();
        return img;
    }
}
