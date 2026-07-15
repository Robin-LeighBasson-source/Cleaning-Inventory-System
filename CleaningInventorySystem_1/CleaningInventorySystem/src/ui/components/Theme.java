package ui.components;

import java.awt.*;

/**
 * Single source of truth for the application's colour palette and fonts.
 * Every screen pulls from here, which is what keeps the whole system
 * looking like one cohesive product instead of a pile of default Swing
 * dialogs bolted together.
 */
public final class Theme {

    private Theme() { }

    public static final Color PRIMARY_DARK   = new Color(0x0E3B2E);   // deep forest green
    public static final Color PRIMARY        = new Color(0x14532D);   // brand green
    public static final Color PRIMARY_LIGHT  = new Color(0x2F855A);
    public static final Color ACCENT         = new Color(0x22C55E);   // fresh green accent
    public static final Color ACCENT_HOVER   = new Color(0x16A34A);

    public static final Color SIDEBAR_BG     = new Color(0x0F2A21);
    public static final Color SIDEBAR_HOVER  = new Color(0x1B4536);
    public static final Color SIDEBAR_ACTIVE = new Color(0x22C55E);

    public static final Color BG_LIGHT       = new Color(0xF4F7F5);
    public static final Color CARD_BG        = Color.WHITE;
    public static final Color BORDER         = new Color(0xE2E8E4);

    public static final Color TEXT_DARK      = new Color(0x1F2933);
    public static final Color TEXT_MUTED     = new Color(0x6B7280);
    public static final Color TEXT_ON_DARK   = new Color(0xF1F5F2);

    public static final Color DANGER         = new Color(0xDC2626);
    public static final Color DANGER_BG      = new Color(0xFEE2E2);
    public static final Color WARNING        = new Color(0xD97706);
    public static final Color WARNING_BG     = new Color(0xFEF3C7);
    public static final Color SUCCESS        = new Color(0x16A34A);
    public static final Color SUCCESS_BG     = new Color(0xDCFCE7);
    public static final Color INFO_BG        = new Color(0xE0F2FE);
    public static final Color INFO           = new Color(0x0284C7);

    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_SUBHEAD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_STAT    = new Font("Segoe UI", Font.BOLD, 30);
    public static final Font FONT_BUTTON  = new Font("Segoe UI", Font.BOLD, 13);
}
