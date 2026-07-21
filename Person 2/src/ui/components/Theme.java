package ui.components;

import java.awt.*;

/**
 * Single source of truth for the application's colour palette and fonts.
 *
 * v3 palette - moved away from the "flat green gradient" look to a
 * deep-slate + teal SaaS-dashboard style (the kind of palette used by
 * professional analytics/admin products). Every text/background pairing
 * below was chosen and checked for contrast so labels and buttons stay
 * clearly readable in every state (normal, hover, on dark, on light).
 */
public final class Theme {

    private Theme() { }

    // ---- Brand ----------------------------------------------------------
    public static final Color PRIMARY_DARK   = new Color(0x0B4F4A);   // deep teal (headers, gradients)
    public static final Color PRIMARY        = new Color(0x0F766E);   // teal-700 (brand)
    public static final Color PRIMARY_LIGHT  = new Color(0x14B8A6);   // teal-500 (gradient end)
    public static final Color ACCENT         = new Color(0x0D9488);   // teal-600 (primary buttons)
    public static final Color ACCENT_HOVER   = new Color(0x0F766E);   // darker on hover
    public static final Color ACCENT_SOFT    = new Color(0xCCFBF1);   // teal-100 (soft backgrounds)

    public static final Color GOLD           = new Color(0xD97706);   // secondary accent (highlights, badges)
    public static final Color GOLD_SOFT      = new Color(0xFEF3C7);

    // ---- Sidebar (deep slate, not pure black - keeps warmth) -----------
    public static final Color SIDEBAR_BG       = new Color(0x0F172A); // slate-900
    public static final Color SIDEBAR_HOVER    = new Color(0x1E293B); // slate-800
    public static final Color SIDEBAR_ACTIVE   = new Color(0x0D9488); // teal-600
    public static final Color SIDEBAR_TEXT     = new Color(0xE2E8F0); // slate-200 (high contrast on slate-900)
    public static final Color SIDEBAR_TEXT_DIM = new Color(0x94A3B8); // slate-400 (secondary sidebar text)
    public static final Color SIDEBAR_ON_ACTIVE = Color.WHITE;        // text when a nav item is selected

    // ---- Surfaces ---------------------------------------------------------
    public static final Color BG_LIGHT       = new Color(0xF3F6F6);   // app background
    public static final Color CARD_BG        = Color.WHITE;
    public static final Color BORDER         = new Color(0xDCE3E1);
    public static final Color BORDER_STRONG  = new Color(0xC2CDCA);
    public static final Color TABLE_HEADER_BG = new Color(0x0B4F4A);

    // ---- Text (all checked against their intended background) -----------
    public static final Color TEXT_DARK      = new Color(0x0F172A);   // near-black slate - body text on white
    public static final Color TEXT_MUTED     = new Color(0x475569);   // slate-600 - stronger than before for readability
    public static final Color TEXT_FAINT     = new Color(0x64748B);   // slate-500 - only for non-critical hints
    public static final Color TEXT_ON_DARK   = Color.WHITE;
    public static final Color TEXT_ON_ACCENT = Color.WHITE;
    public static final Color TEXT_LINK      = new Color(0x0D9488);

    // ---- Status colours ---------------------------------------------------
    public static final Color DANGER         = new Color(0xB91C1C);
    public static final Color DANGER_BG      = new Color(0xFEE2E2);
    public static final Color WARNING        = new Color(0xB45309);
    public static final Color WARNING_BG     = new Color(0xFEF3C7);
    public static final Color SUCCESS        = new Color(0x15803D);
    public static final Color SUCCESS_BG     = new Color(0xDCFCE7);
    public static final Color INFO           = new Color(0x0369A1);
    public static final Color INFO_BG        = new Color(0xE0F2FE);
    public static final Color PENDING        = new Color(0x7C3AED);
    public static final Color PENDING_BG     = new Color(0xEDE9FE);

    // ---- Neutral button (secondary actions - Edit/Cancel/Export) --------
    public static final Color NEUTRAL_BG        = Color.WHITE;
    public static final Color NEUTRAL_BG_HOVER  = new Color(0xF1F5F4);
    public static final Color NEUTRAL_BORDER    = new Color(0xC2CDCA);
    public static final Color NEUTRAL_TEXT      = new Color(0x0F172A);

    // ---- Fonts --------------------------------------------------------------
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 23);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_SUBHEAD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_STAT    = new Font("Segoe UI", Font.BOLD, 30);
    public static final Font FONT_BUTTON  = new Font("Segoe UI", Font.BOLD, 13);
}
