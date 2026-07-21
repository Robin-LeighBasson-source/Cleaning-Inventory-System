package ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

/**
 * The application's logo: a graduation cap (university) resting above a
 * sparkle/shine mark (cleanliness), on a rounded-square teal badge. Drawn
 * entirely in Java2D so it renders crisply at any size with no external
 * image asset - used as the window/taskbar icon, and inline as a brand
 * mark on the login screen, sidebar, splash screen and About dialog.
 */
public final class AppLogo {

    private AppLogo() { }

    /** Renders the logo into the given Graphics2D at (x, y) with the given size. */
    public static void paint(Graphics2D g2in, int x, int y, int size) {
        Graphics2D g2 = (Graphics2D) g2in.create();
        g2.translate(x, y);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // --- Badge background: rounded square with a subtle diagonal gradient
        RoundRectangle2D badge = new RoundRectangle2D.Double(0, 0, size, size, size * 0.28, size * 0.28);
        GradientPaint gradient = new GradientPaint(0, 0, new Color(0x0F766E), size, size, new Color(0x14B8A6));
        g2.setPaint(gradient);
        g2.fill(badge);

        // Soft inner highlight for depth
        g2.setPaint(new Color(255, 255, 255, 28));
        g2.fill(new Ellipse2D.Double(size * 0.08, -size * 0.15, size * 0.9, size * 0.7));

        // --- Graduation cap (mortarboard), centered in the upper-middle
        double capCenterX = size * 0.5;
        double capCenterY = size * 0.40;
        double capW = size * 0.62;
        double capH = size * 0.22;

        Path2D capTop = new Path2D.Double();
        capTop.moveTo(capCenterX, capCenterY - capH);
        capTop.lineTo(capCenterX + capW / 2, capCenterY);
        capTop.lineTo(capCenterX, capCenterY + capH);
        capTop.lineTo(capCenterX - capW / 2, capCenterY);
        capTop.closePath();
        g2.setColor(Color.WHITE);
        g2.fill(capTop);

        // Cap base (the head band under the flat top)
        double bandW = size * 0.30;
        double bandH = size * 0.14;
        RoundRectangle2D band = new RoundRectangle2D.Double(
                capCenterX - bandW / 2, capCenterY + capH * 0.15, bandW, bandH, bandH * 0.4, bandH * 0.4);
        g2.fill(band);

        // Tassel: a short cord from the centre button down to a small bead
        double buttonX = capCenterX;
        double buttonY = capCenterY;
        g2.setStroke(new BasicStroke((float) (size * 0.03), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(0xFDE68A));
        Path2D tassel = new Path2D.Double();
        tassel.moveTo(buttonX + capW * 0.14, buttonY - capH * 0.1);
        tassel.curveTo(
                buttonX + capW * 0.30, buttonY + capH * 0.6,
                buttonX + capW * 0.22, buttonY + capH * 1.6,
                buttonX + capW * 0.20, buttonY + capH * 2.1);
        g2.draw(tassel);
        g2.setColor(new Color(0xFBBF24));
        double beadR = size * 0.045;
        g2.fill(new Ellipse2D.Double(buttonX + capW * 0.20 - beadR / 2, buttonY + capH * 2.1 - beadR / 2, beadR, beadR));

        // Centre button on the cap
        g2.setColor(new Color(0xFDE68A));
        double dotR = size * 0.035;
        g2.fill(new Ellipse2D.Double(buttonX - dotR / 2, buttonY - dotR / 2, dotR, dotR));

        // --- Sparkle / shine marks beneath the cap (represents cleanliness)
        g2.setColor(Color.WHITE);
        drawSparkle(g2, size * 0.30, size * 0.78, size * 0.10);
        drawSparkle(g2, size * 0.68, size * 0.72, size * 0.065);

        g2.dispose();
    }

    /** A small 4-point "twinkle" star, drawn as two crossed diamonds. */
    private static void drawSparkle(Graphics2D g2, double cx, double cy, double r) {
        Path2D star = new Path2D.Double();
        star.moveTo(cx, cy - r);
        star.curveTo(cx + r * 0.15, cy - r * 0.15, cx + r * 0.85, cy - r * 0.15, cx + r, cy);
        star.curveTo(cx + r * 0.15, cy + r * 0.15, cx + r * 0.15, cy + r * 0.85, cx, cy + r);
        star.curveTo(cx - r * 0.15, cy + r * 0.15, cx - r * 0.85, cy + r * 0.15, cx - r, cy);
        star.curveTo(cx - r * 0.15, cy - r * 0.15, cx - r * 0.15, cy - r * 0.85, cx, cy - r);
        star.closePath();
        g2.fill(star);
    }

    /** Renders the logo to a standalone Image, for use as a window/taskbar icon. */
    public static Image getImage(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        paint(g2, 0, 0, size);
        g2.dispose();
        return img;
    }

    /** A small reusable Swing component that paints the logo at a fixed size. */
    public static class Badge extends JComponent {
        private final int size;

        public Badge(int size) {
            this.size = size;
            setPreferredSize(new Dimension(size, size));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            AppLogo.paint((Graphics2D) g, 0, 0, size);
        }
    }
}
