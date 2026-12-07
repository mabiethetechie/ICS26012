package gui;

import cpu.FCFSScheduler;
import cpu.PriorityScheduler;
import disk.Direction;
import disk.LookScheduler;
import disk.ScanScheduler;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

/**
 * Entry point of the integrated CPU and Disk Scheduling Simulator.
 *
 * One window with a CardLayout: the main menu and the four algorithm
 * screens are "cards", so the user switches between algorithms without
 * opening separate programs. Every module has Back to Main Menu, Reset/Clear,
 * Load Sample Data and Exit.
 */
public class MainApp extends JFrame {

    private static final String MENU = "menu";
    private static final String FCFS = "fcfs";
    private static final String PRIORITY = "priority";
    private static final String SCAN = "scan";
    private static final String LOOK = "look";

    // ---- Sample data for the Load Sample Data buttons ----
    // Replace with the facilitator's practice problem sets if required.

    /** FCFS sample (from Semana's original Main.java): CPU idle from 9 to 15. */
    private static final int[][] FCFS_SAMPLE = {
            // pid, arrival, burst, priority (unused)
            {1, 0, 5, 0},
            {2, 2, 3, 0},
            {3, 4, 1, 0},
            {4, 15, 4, 0},
    };

    /** Priority sample (from Agcanas's original PriorityFrame.java), 10 processes. */
    private static final int[][] PRIORITY_SAMPLE = {
            {1, 2, 4, 2},
            {2, 3, 3, 1},
            {3, 4, 2, 1},
            {4, 12, 3, 0},
            {5, 12, 2, 2},
            {6, 20, 2, 1},
            {7, 20, 4, 3},
            {8, 26, 2, 0},
            {9, 26, 1, 0},
            {10, 32, 3, 2},
    };

    /** Same disk data set for SCAN and LOOK so the two can be compared. */
    private static final DiskSchedulingPanel.DiskSample DISK_SAMPLE =
            new DiskSchedulingPanel.DiskSample(200, 53, Direction.UP,
                    new int[]{98, 183, 37, 122, 14, 124, 65, 67});

    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);

    public MainApp() {
        super("CPU and Disk Scheduling Simulator - " + GroupInfo.SECTION);

        Runnable backToMenu = () -> showCard(MENU);
        cardPanel.add(createMenu(), MENU);
        cardPanel.add(new CpuSchedulingPanel(new FCFSScheduler(), GroupInfo.FCFS_OWNER,
                FCFS_SAMPLE, backToMenu), FCFS);
        cardPanel.add(new CpuSchedulingPanel(new PriorityScheduler(), GroupInfo.PRIORITY_OWNER,
                PRIORITY_SAMPLE, backToMenu), PRIORITY);
        cardPanel.add(new DiskSchedulingPanel(new ScanScheduler(), GroupInfo.SCAN_OWNER,
                DISK_SAMPLE, backToMenu), SCAN);
        cardPanel.add(new DiskSchedulingPanel(new LookScheduler(), GroupInfo.LOOK_OWNER,
                DISK_SAMPLE, backToMenu), LOOK);
        setContentPane(cardPanel);

        // Closing the window asks first, same as the Exit button.
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                Ui.confirmExit(MainApp.this);
            }
        });

        setMinimumSize(new Dimension(1050, 700));
        setSize(1280, 860);
        setLocationRelativeTo(null);
    }

    private void showCard(String name) {
        cards.show(cardPanel, name);
    }

    /** Main menu laid out like the reference: title, stacked buttons, Exit. */
    private JPanel createMenu() {
        JPanel column = new JPanel(new BorderLayout(10, 14));
        column.setBackground(Ui.BACKGROUND);
        column.setPreferredSize(new Dimension(440, 640));

        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        JLabel title = new JLabel("Scheduling Algorithms", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(Ui.TITLE_COLOR);
        JLabel subtitle = new JLabel("CPU and Disk Scheduling Simulator  |  " + GroupInfo.SECTION,
                SwingConstants.CENTER);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(90, 90, 110));
        titles.add(title);
        titles.add(subtitle);
        column.add(titles, BorderLayout.NORTH);

        JPanel groups = new JPanel(new GridLayout(2, 1, 0, 12));
        groups.setOpaque(false);
        groups.add(menuGroup("CPU Scheduling",
                menuButton("FCFS - CPU", FCFS),
                menuButton("Priority (Non-Preemptive) - CPU", PRIORITY)));
        groups.add(menuGroup("Disk Scheduling",
                menuButton("SCAN - DISK", SCAN),
                menuButton("LOOK - DISK", LOOK)));
        column.add(groups, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(1, 2, 12, 0));
        bottom.setOpaque(false);
        JButton about = bigButton("About", new Color(70, 110, 180));
        about.addActionListener(e -> showAbout());
        JButton exit = bigButton("Exit", Ui.RED);
        exit.addActionListener(e -> Ui.confirmExit(this));
        bottom.add(about);
        bottom.add(exit);
        bottom.setPreferredSize(new Dimension(440, 60));
        column.add(bottom, BorderLayout.SOUTH);

        // Centre the column in the big window.
        JPanel menu = new JPanel(new GridBagLayout());
        menu.setBackground(Ui.BACKGROUND);
        menu.add(column);
        return menu;
    }

    private static JPanel menuGroup(String title, JButton first, JButton second) {
        JPanel group = new JPanel(new GridLayout(2, 1, 0, 10));
        group.setOpaque(false);
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(150, 150, 190)), title);
        border.setTitleFont(new Font("Arial", Font.BOLD, 14));
        border.setTitleColor(Ui.TITLE_COLOR);
        group.setBorder(BorderFactory.createCompoundBorder(border, new EmptyBorder(6, 10, 10, 10)));
        group.add(first);
        group.add(second);
        return group;
    }

    private JButton menuButton(String text, String card) {
        JButton button = bigButton(text, new Color(70, 110, 180));
        button.addActionListener(e -> showCard(card));
        return button;
    }

    private static JButton bigButton(String text, Color outline) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setBackground(Color.WHITE);
        button.setBorder(BorderFactory.createLineBorder(outline, 2));
        return button;
    }

    /** About screen: section and all group members with their algorithms. */
    private void showAbout() {
        StringBuilder html = new StringBuilder("<html><body style='width: 470px; font-family: sans-serif'>");
        html.append("<h2 style='color:#323264'>CPU and Disk Scheduling Simulator</h2>");
        html.append("<p>").append(GroupInfo.COURSE).append("<br>Alternative Assessment - Final Period</p>");
        html.append("<p><b>Section:</b> ").append(GroupInfo.SECTION).append("</p>");
        html.append("<p><b>Members and assigned algorithms:</b></p><table cellpadding='3'>");
        for (String[] member : GroupInfo.MEMBERS) {
            html.append("<tr><td><b>").append(member[0]).append("</b></td><td>")
                    .append(member[1]).append("</td></tr>");
        }
        
        JOptionPane.showMessageDialog(this, html.toString(), "About", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // The default look and feel is fine if this fails.
        }
        SwingUtilities.invokeLater(() -> new MainApp().setVisible(true));
    }
}
