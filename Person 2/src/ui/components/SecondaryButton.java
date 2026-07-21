package ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * The neutral counterpart to RoundedButton - used for secondary actions
 * (Edit, Cancel, Export, Refresh) that shouldn't compete visually with the
 * primary teal action button on the same screen. Always renders dark text
 * on a white/bordered background, so it stays legible under every look
 * and feel instead of inheriting an OS theme's button colours.
 */
public class SecondaryButton extends JButton {

    private boolean hovering = false;
    private final boolean danger;

    public SecondaryButton(String text) {
        this(text, false);
    }

    public SecondaryButton(String text, boolean danger) {
        super(text);
        this.danger = danger;

        // See RoundedButton for why this is necessary under Nimbus.
        setUI(new javax.swing.plaf.basic.BasicButtonUI());

        setContentAreaFilled(false);
        setOpaque(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setForeground(danger ? Theme.DANGER : Theme.NEUTRAL_TEXT);
        setFont(Theme.FONT_SUBHEAD);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hovering = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hovering = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color bg = isEnabled() ? (hovering ? Theme.NEUTRAL_BG_HOVER : Theme.NEUTRAL_BG) : new Color(0xF1F5F4);
        Color border = danger && hovering ? Theme.DANGER : Theme.NEUTRAL_BORDER;

        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
        g2.setColor(border);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
        g2.dispose();

        setForeground(isEnabled() ? (danger ? Theme.DANGER : Theme.NEUTRAL_TEXT) : Theme.TEXT_FAINT);
        super.paintComponent(g);
    }
}
