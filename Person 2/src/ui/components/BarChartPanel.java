package ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A small, hand-drawn vertical bar chart with no external charting
 * dependency - just Java2D. Bars animate in from zero height the first
 * time real data is loaded, which is a small touch that makes the
 * dashboard feel alive rather than static.
 */
public class BarChartPanel extends JPanel {

    private Map<String, Integer> data = new LinkedHashMap<>();
    private final Color barColor;
    private final Color barColorAlt;
    private double progress = 1.0; // 0..1 animation progress
    private Timer animator;

    public BarChartPanel(Color barColor, Color barColorAlt) {
        this.barColor = barColor;
        this.barColorAlt = barColorAlt;
        setOpaque(false);
        setPreferredSize(new Dimension(100, 180));
    }

    public void setData(Map<String, Integer> newData) {
        this.data = newData == null ? new LinkedHashMap<>() : newData;
        animateIn();
    }

    private void animateIn() {
        if (animator != null && animator.isRunning()) animator.stop();
        progress = 0.0;
        animator = new Timer(15, null);
        animator.addActionListener(e -> {
            progress += 0.06;
            if (progress >= 1.0) {
                progress = 1.0;
                animator.stop();
            }
            repaint();
        });
        animator.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        int bottomPad = 28, topPad = 10;
        int chartHeight = h - bottomPad - topPad;

        if (data.isEmpty()) {
            g2.setColor(Theme.TEXT_MUTED);
            g2.setFont(Theme.FONT_SMALL);
            g2.drawString("No data yet", w / 2 - 30, h / 2);
            g2.dispose();
            return;
        }

        int max = data.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        if (max == 0) max = 1;

        int n = data.size();
        int gap = 14;
        int barWidth = Math.max(18, (w - gap * (n + 1)) / n);
        int x = gap;
        int i = 0;

        g2.setColor(Theme.BORDER);
        g2.drawLine(0, h - bottomPad, w, h - bottomPad);

        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            int fullBarHeight = (int) ((entry.getValue() / (double) max) * chartHeight);
            int animatedHeight = (int) (fullBarHeight * progress);
            int barY = h - bottomPad - animatedHeight;

            Color c = (i % 2 == 0) ? barColor : barColorAlt;
            g2.setColor(c);
            g2.fill(new RoundRectangle2D.Double(x, barY, barWidth, animatedHeight, 8, 8));

            // Value label above the bar
            if (entry.getValue() > 0) {
                g2.setColor(Theme.TEXT_DARK);
                g2.setFont(Theme.FONT_SMALL);
                String valText = String.valueOf(entry.getValue());
                int textW = g2.getFontMetrics().stringWidth(valText);
                g2.drawString(valText, x + barWidth / 2 - textW / 2, Math.max(barY - 4, 12));
            }

            // Category label below axis
            g2.setColor(Theme.TEXT_MUTED);
            g2.setFont(Theme.FONT_SMALL);
            String label = entry.getKey();
            if (label.length() > 10) label = label.substring(0, 9) + "\u2026";
            int labelW = g2.getFontMetrics().stringWidth(label);
            g2.drawString(label, x + barWidth / 2 - labelW / 2, h - bottomPad + 16);

            x += barWidth + gap;
            i++;
        }

        g2.dispose();
    }
}
