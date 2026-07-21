package ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * A flat, rounded-corner button used throughout the app instead of the
 * default platform button, so the whole interface reads as one designed
 * product rather than stock Swing widgets.
 */
public class RoundedButton extends JButton {

    private Color baseColor;
    private final Color hoverColor;
    private final Color textColor;
    private final int arc;

    public RoundedButton(String text, Color baseColor, Color hoverColor, Color textColor) {
        this(text, baseColor, hoverColor, textColor, 10);
    }

    public RoundedButton(String text, Color baseColor, Color hoverColor, Color textColor, int arc) {
        super(text);
        this.baseColor = baseColor;
        this.hoverColor = hoverColor;
        this.textColor = textColor;
        this.arc = arc;

        // Strip away the look-and-feel's own button painter (Nimbus in
        // particular ignores setContentAreaFilled(false) and paints its
        // own skin regardless) so our custom paintComponent below is the
        // only thing that ever draws this button, on every platform.
        setUI(new javax.swing.plaf.basic.BasicButtonUI());

        setContentAreaFilled(false);
        setOpaque(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setForeground(textColor);
        setFont(Theme.FONT_BUTTON);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { setBackground(hoverColor); repaint(); }
            @Override public void mouseExited(MouseEvent e) { setBackground(baseColor); repaint(); }
        });
        setBackground(baseColor);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isEnabled() ? getBackground() : new Color(0xB9C2BD));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
        g2.dispose();
        super.paintComponent(g);
    }
}
