package ui;

import ui.components.RoundedButton;
import ui.components.SecondaryButton;
import ui.components.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.function.Consumer;

/**
 * Builds the standard header used at the top of every CRUD screen:
 * a title + subtitle on the left, a search box and "Add" button on the
 * right. Centralising this keeps every module's layout identical, which
 * is what makes the navigation feel consistent across the whole app.
 */
public final class PanelHeaderFactory {

    private PanelHeaderFactory() { }

    public static JPanel build(String title, String subtitle,
                                Consumer<JTextField> searchFieldConsumer,
                                Consumer<String> onSearch,
                                String addButtonText,
                                Runnable onAdd) {

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(Theme.TEXT_DARK);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(Theme.FONT_BODY);
        subLabel.setForeground(Theme.TEXT_MUTED);
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(titleLabel);
        titleBlock.add(subLabel);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        JTextField searchField = new JTextField(18);
        searchField.setFont(Theme.FONT_BODY);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true), new EmptyBorder(7, 10, 7, 10)));
        searchField.putClientProperty("JTextField.placeholderText", "Search...");
        searchFieldConsumer.accept(searchField);

        SecondaryButton searchBtn = new SecondaryButton("Search");
        searchBtn.setFocusPainted(false);
        searchBtn.addActionListener(e -> onSearch.accept(searchField.getText()));
        searchField.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { onSearch.accept(searchField.getText()); }
        });

        RoundedButton addBtn = new RoundedButton(addButtonText, Theme.ACCENT, Theme.ACCENT_HOVER, Color.WHITE);
        addBtn.addActionListener(e -> onAdd.run());

        actions.add(searchField);
        actions.add(searchBtn);
        actions.add(addBtn);

        header.add(titleBlock, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        return header;
    }
}
