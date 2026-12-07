package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Small helpers so every screen looks the same (title bar, buttons,
 * error dialogs, exit confirmation).
 */
final class Ui {
    static final Color TITLE_COLOR = new Color(50, 50, 100);
    static final Color BACKGROUND = new Color(240, 240, 245);
    static final Color RED = new Color(200, 60, 60);

    private Ui() {
    }

    /** A plain button with a coloured outline, like the reference screens. */
    static JButton button(String text, Color outline) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setBackground(Color.WHITE);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(outline, 1),
                new EmptyBorder(4, 12, 4, 12)));
        return b;
    }

    /**
     * Header shown at the top of every algorithm module:
     * [Back to Main Menu]   TITLE / owner   [Exit]
     */
    static JPanel moduleHeader(String title, String owner, Runnable onBack, Component parent) {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setBorder(new EmptyBorder(0, 0, 6, 0));

        JButton back = button("< Back to Main Menu", new Color(70, 110, 180));
        back.addActionListener(e -> onBack.run());
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.add(back);
        left.setPreferredSize(new Dimension(190, 30));

        JPanel center = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(TITLE_COLOR);
        center.add(titleLabel, BorderLayout.CENTER);

        JButton exit = button("Exit", RED);
        exit.addActionListener(e -> confirmExit(parent));
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.add(exit);
        right.setPreferredSize(new Dimension(190, 30));

        header.add(left, BorderLayout.WEST);
        header.add(center, BorderLayout.CENTER);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    static void confirmExit(Component parent) {
        int answer = JOptionPane.showConfirmDialog(parent, "Are you sure you want to exit?",
                "Confirm Exit", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    /**
     * Parses a whole number typed by the user and checks its range.
     * Throws IllegalArgumentException with a message ready for the error dialog.
     */
    static int parseInt(String text, String fieldName, int min, int max) {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        int parsed;
        try {
            parsed = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a whole number (you entered \""
                    + value + "\").");
        }
        if (parsed < min || parsed > max) {
            throw new IllegalArgumentException(fieldName + " must be between " + min + " and " + max
                    + " (you entered " + parsed + ").");
        }
        return parsed;
    }

    static String format2(double value) {
        return String.format("%.2f", value);
    }
}
