package gui;

import disk.Direction;
import disk.DiskScheduleResult;
import disk.DiskScheduler;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * One screen used by every disk scheduling module (SCAN, LOOK, ...).
 * Layout follows the C-LOOK reference screen: Input on the left,
 * Visualization of the head path on the right, Result underneath.
 * The scheduler is passed in, so SCAN and LOOK share this screen.
 */
class DiskSchedulingPanel extends JPanel {
    static final int MAX_DISK_SIZE = 100000;
    static final int MAX_REQUESTS = 1000;

    private static final String DIR_UP = "Toward higher cylinders (Right / Up, toward N-1)";
    private static final String DIR_DOWN = "Toward lower cylinders (Left / Down, toward 0)";

    private final DiskScheduler scheduler;
    private final DiskSample sample;

    private final JTextField diskSizeField = new JTextField("200", 8);
    private final JTextField headField = new JTextField(8);
    private final JComboBox<String> directionBox = new JComboBox<String>(new String[]{DIR_UP, DIR_DOWN});
    private final JTextArea requestArea = new JTextArea(5, 22);
    private final JLabel requestCountLabel = new JLabel("0 requests entered");

    private final DefaultTableModel stepModel;
    private final HeadPathPanel pathPanel = new HeadPathPanel();

    private final JLabel seekSequenceLabel = resultLabel();
    private final JLabel headPathLabel = resultLabel();
    private final JLabel totalLabel = resultLabel();
    private final JLabel averageLabel = resultLabel();

    /** Sample problem for the Load Sample Data button. */
    static class DiskSample {
        final int diskSize;
        final int head;
        final Direction direction;
        final int[] requests;

        DiskSample(int diskSize, int head, Direction direction, int[] requests) {
            this.diskSize = diskSize;
            this.head = head;
            this.direction = direction;
            this.requests = requests;
        }
    }

    DiskSchedulingPanel(DiskScheduler scheduler, String owner, DiskSample sample, Runnable onBack) {
        super(new BorderLayout(8, 8));
        this.scheduler = scheduler;
        this.sample = sample;
        setBorder(new EmptyBorder(10, 12, 10, 12));

        stepModel = new DefaultTableModel(new String[]{"Step", "From", "To", "Head Movement", "Note"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        add(Ui.moduleHeader(scheduler.getName() + " Disk Scheduling", owner, onBack, this),
                BorderLayout.NORTH);

        JPanel left = new JPanel(new BorderLayout(0, 8));
        left.add(createInputPanel(), BorderLayout.NORTH);
        left.add(createStepTable(), BorderLayout.CENTER);
        left.setPreferredSize(new Dimension(470, 600));
        left.setMinimumSize(new Dimension(360, 300));

        JPanel right = new JPanel(new BorderLayout(0, 8));
        JScrollPane pathScroll = new JScrollPane(pathPanel);
        pathScroll.getVerticalScrollBar().setUnitIncrement(16);
        JPanel visual = new JPanel(new BorderLayout());
        visual.setBorder(BorderFactory.createTitledBorder("Visualization - Disk Head Path"));
        visual.add(pathScroll, BorderLayout.CENTER);
        right.add(visual, BorderLayout.CENTER);
        right.add(createResultPanel(), BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(0.0);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        requestArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateRequestCount(); }
            @Override public void removeUpdate(DocumentEvent e) { updateRequestCount(); }
            @Override public void changedUpdate(DocumentEvent e) { updateRequestCount(); }
        });
    }

    // ------------------------------------------------------------ layout

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Input"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        addRow(panel, c, 0, "Disk Size N (cylinders 0 to N-1):", diskSizeField);
        addRow(panel, c, 1, "Initial Head Position:", headField);
        addRow(panel, c, 2, "Initial Direction:", directionBox);

        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        panel.add(new JLabel("Request Queue (cylinder numbers, separated by commas or spaces):"), c);

        requestArea.setLineWrap(true);
        requestArea.setWrapStyleWord(true);
        requestArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        c.gridy = 4;
        c.fill = GridBagConstraints.BOTH;
        JScrollPane requestScroll = new JScrollPane(requestArea);
        requestScroll.setPreferredSize(new Dimension(300, 95));
        requestScroll.setMinimumSize(new Dimension(200, 95));
        panel.add(requestScroll, c);

        c.gridy = 5;
        c.fill = GridBagConstraints.HORIZONTAL;
        requestCountLabel.setForeground(new Color(90, 90, 90));
        panel.add(requestCountLabel, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        JButton calculate = Ui.button("Calculate", new Color(60, 170, 90));
        JButton sampleButton = Ui.button("Load Sample Data", new Color(150, 110, 200));
        JButton clear = Ui.button("Reset / Clear", new Color(220, 180, 40));
        calculate.addActionListener(e -> calculate());
        sampleButton.addActionListener(e -> loadSampleData());
        clear.addActionListener(e -> resetAll());
        buttons.add(calculate);
        buttons.add(sampleButton);
        buttons.add(clear);
        c.gridy = 6;
        panel.add(buttons, c);
        return panel;
    }

    private static void addRow(JPanel panel, GridBagConstraints c, int row, String label,
                               java.awt.Component field) {
        c.gridwidth = 1;
        c.gridy = row;
        c.gridx = 0;
        c.weightx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(field, c);
    }

    private JPanel createStepTable() {
        JTable table = new JTable(stepModel);
        table.setRowHeight(21);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        int[] widths = {40, 50, 50, 120, 150};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Head Movement per Step"));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createResultPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Result"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 6, 2, 6);
        c.anchor = GridBagConstraints.NORTHWEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        String[] titles = {"Order of Service (Seek Sequence):", "Head Path:",
                "Total Head Movement:", "Average Seek Distance:"};
        JLabel[] values = {seekSequenceLabel, headPathLabel, totalLabel, averageLabel};
        for (int i = 0; i < titles.length; i++) {
            c.gridy = i;
            c.gridx = 0;
            c.weightx = 0;
            JLabel title = new JLabel(titles[i]);
            title.setFont(new Font("SansSerif", Font.BOLD, 12));
            panel.add(title, c);
            c.gridx = 1;
            c.weightx = 1;
            panel.add(values[i], c);
        }
        totalLabel.setForeground(new Color(20, 140, 90));
        averageLabel.setForeground(new Color(30, 110, 220));
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        averageLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        clearResults();
        return panel;
    }

    private static JLabel resultLabel() {
        JLabel label = new JLabel("-");
        label.setFont(new Font("SansSerif", Font.PLAIN, 13));
        return label;
    }

    // ------------------------------------------------------------ actions

    private void updateRequestCount() {
        String text = requestArea.getText().trim();
        int count = text.isEmpty() ? 0 : text.split("[\\s,;]+").length;
        requestCountLabel.setText(count + (count == 1 ? " request entered" : " requests entered"));
    }

    /** Splits the request text into numbers, with a clear message for bad entries. */
    private int[] parseRequests() {
        String text = requestArea.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("The request queue is empty. "
                    + "Enter at least one cylinder number.");
        }
        String[] parts = text.split("[\\s,;]+");
        if (parts.length > MAX_REQUESTS) {
            throw new IllegalArgumentException("A maximum of " + MAX_REQUESTS + " requests is supported.");
        }
        List<Integer> values = new ArrayList<Integer>();
        for (int i = 0; i < parts.length; i++) {
            try {
                values.add(Integer.parseInt(parts[i]));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Request #" + (i + 1) + " (\"" + parts[i]
                        + "\") is not a whole number. Use only cylinder numbers separated by commas or spaces.");
            }
        }
        int[] requests = new int[values.size()];
        for (int i = 0; i < requests.length; i++) requests[i] = values.get(i);
        return requests;
    }

    private void calculate() {
        try {
            int diskSize = Ui.parseInt(diskSizeField.getText(), "Disk Size", 1, MAX_DISK_SIZE);
            int head = Ui.parseInt(headField.getText(), "Initial Head Position", 0, diskSize - 1);
            int[] requests = parseRequests();
            Direction direction = directionBox.getSelectedIndex() == 0 ? Direction.UP : Direction.DOWN;

            // Range checks for every request are done by the scheduler itself.
            showResults(scheduler.schedule(requests, head, diskSize, direction));
        } catch (IllegalArgumentException ex) {
            clearResults();
            Ui.showError(this, ex.getMessage());
        }
    }

    private void showResults(DiskScheduleResult r) {
        stepModel.setRowCount(0);
        List<DiskScheduleResult.Step> steps = r.getSteps();
        for (int i = 0; i < steps.size(); i++) {
            DiskScheduleResult.Step s = steps.get(i);
            String note = s.isRequestServed()
                    ? (s.getDistance() == 0 ? "Request served (no movement)" : "Request served")
                    : "Disk end (no request)";
            stepModel.addRow(new Object[]{i + 1, s.getFrom(), s.getTo(),
                    "|" + s.getTo() + " - " + s.getFrom() + "| = " + s.getDistance(), note});
        }

        seekSequenceLabel.setText(wrap(join(r.getServiceOrder())));
        headPathLabel.setText(wrap(join(r.getPath())));
        totalLabel.setText(wrap(r.getCalculation() + " cylinders"));
        averageLabel.setText(r.getTotalHeadMovement() + " / " + r.getRequestCount() + " requests = "
                + Ui.format2(r.getAverageSeekDistance()) + " cylinders");
        pathPanel.setResult(r);
    }

    private static String join(List<Integer> values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) sb.append(" -> ");
            sb.append(values.get(i));
        }
        return sb.toString();
    }

    /** HTML label so long sequences wrap instead of being cut off. */
    private static String wrap(String text) {
        return "<html><body style='width: 430px'>" + text.replace(">", "&gt;") + "</body></html>";
    }

    private void loadSampleData() {
        diskSizeField.setText(Integer.toString(sample.diskSize));
        headField.setText(Integer.toString(sample.head));
        directionBox.setSelectedIndex(sample.direction == Direction.UP ? 0 : 1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sample.requests.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(sample.requests[i]);
        }
        requestArea.setText(sb.toString());
        clearResults();
    }

    private void resetAll() {
        diskSizeField.setText("200");
        headField.setText("");
        directionBox.setSelectedIndex(0);
        requestArea.setText("");
        clearResults();
    }

    private void clearResults() {
        stepModel.setRowCount(0);
        seekSequenceLabel.setText("-");
        headPathLabel.setText("-");
        totalLabel.setText("-");
        averageLabel.setText("-");
        pathPanel.clear();
    }
}
