package ui;

/** Implemented by any module panel with a search box, so MainFrame's
 *  Ctrl+F shortcut can jump focus to it regardless of which module is open. */
public interface SearchableModule {
    void focusSearchField();
}
