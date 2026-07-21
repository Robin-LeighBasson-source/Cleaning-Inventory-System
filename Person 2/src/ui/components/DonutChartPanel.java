package ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A hand-drawn donut chart used to show stock-by-category breakdown on the
 * dashboard. Sweeps in from 0 degrees on load for a bit of visual delight,
 * again with zero external dependencies - just Graphics2D.
 */
public class DonutChartPanel extends JPanel {

    private static final Color[] PALETTE = {
            Theme.ACCENT, new Color(0x0EA5E9), new Color(0xF59E0B),
            new Color(0x8B5CF6), new Color(0xEC4899), new Color(0x14B8A6)
    };

    private Map<String, Integer> data = new LinkedHashMap<>();
    private double progress = 1.0;
    private Timer animator;

    public DonutChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(160, 160));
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
            progress += 0.05;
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

        int size = Math.min(getWidth(), getHeight()) - 10;
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;
        int thickness = Math.max(14, size / 6);

        int total = data.values().stream().mapToInt(Integer::intValue).sum();
        if (total == 0) {
            g2.setColor(Theme.BORDER);
            g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
            g2.draw(new Arc2D.Double(x, y, size, size, 0, 360, Arc2D.OPEN));
            g2.setColor(Theme.TEXT_MUTED);
            g2.setFont(Theme.FONT_SMALL);
            g2.drawString("No data", x + size / 2 - 24, y + size / 2);
            g2.dispose();
            return;
        }

        double startAngle = 90;
        int colorIdx = 0;
        g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));

        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            double sweep = -(entry.getValue() / (double) total) * 360 * progress;
            g2.setColor(PALETTE[colorIdx % PALETTE.length]);
            g2.draw(new Arc2D.Double(x, y, size, size, startAngle, sweep, Arc2D.OPEN));
            startAngle += sweep;
            colorIdx++;
        }

        g2.setColor(Theme.TEXT_DARK);
        g2.setFont(Theme.FONT_STAT.deriveFont(20f));
        String totalText = String.valueOf(total);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(totalText, x + size / 2 - fm.stringWidth(totalText) / 2, y + size / 2 + 6);
        g2.setColor(Theme.TEXT_MUTED);
        g2.setFont(Theme.FONT_SMALL);
        String unitsLabel = "units";
        g2.drawString(unitsLabel, x + size / 2 - g2.getFontMetrics().stringWidth(unitsLabel) / 2, y + size / 2 + 20);

        g2.dispose();
    }

    /** Returns a legend panel matching this chart's colour order - keep the two in sync. */
    public JPanel buildLegend() {
        JPanel legend = new JPanel();
        legend.setOpaque(false);
        legend.setLayout(new BoxLayout(legend, BoxLayout.Y_AXIS));
        int colorIdx = 0;
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
            row.setOpaque(false);
            JPanel swatch = new JPanel();
            swatch.setPreferredSize(new Dimension(10, 10));
            swatch.setBackground(PALETTE[colorIdx % PALETTE.length]);
            JLabel label = new JLabel(entry.getKey() + "  (" + entry.getValue() + ")");
            label.setFont(Theme.FONT_SMALL);
            label.setForeground(Theme.TEXT_DARK);
            row.add(swatch);
            row.add(label);
            legend.add(row);
            colorIdx++;
        }
        return legend;
    }
}
