package gui;

import cpu.CpuInputValidator;
import cpu.CpuScheduleResult;
import cpu.CpuScheduler;
import cpu.Process;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * One screen used by every CPU scheduling module (FCFS, Priority, ...).
 * Layout follows the FCFS reference screen: Add Process row, Process Queue,
 * Scheduling Results with averages, and the Gantt chart.
 *
 * Built from PriorityFrame (James Matthew A. Agcanas): same validation
 * messages, result columns, metrics and Gantt chart, but the scheduler is
 * passed in, so FCFS and Priority share one screen instead of two copies.
 */
class CpuSchedulingPanel extends JPanel {

    private final CpuScheduler scheduler;
    private final int[][] sampleData;          // {pid, arrival, burst, priority}
    private final boolean usesPriority;

    private final JTextField pidField = new JTextField(5);
    private final JTextField arrivalField = new JTextField(5);
    private final JTextField burstField = new JTextField(5);
    private final JTextField priorityField = new JTextField(5);

    private final DefaultTableModel queueModel;
    private final DefaultTableModel resultModel;
    private final JTable queueTable;
    private final GanttChartPanel ganttChart = new GanttChartPanel();

    private final JLabel avgWaiting = metricValue();
    private final JLabel avgTurnaround = metricValue();
    private final JLabel avgResponse = metricValue();
    private final JLabel cpuUtilization = metricValue();
    private final JLabel throughput = metricValue();
    private final JLabel timeSummary = new JLabel(" ");

    CpuSchedulingPanel(CpuScheduler scheduler, String owner, int[][] sampleData, Runnable onBack) {
        super(new BorderLayout(8, 8));
        this.scheduler = scheduler;
        this.sampleData = sampleData;
        this.usesPriority = scheduler.usesPriority();
        setBorder(new EmptyBorder(10, 12, 10, 12));

        queueModel = readOnlyModel(usesPriority
                ? new String[]{"Process ID", "Arrival Time", "Burst Time", "Priority"}
                : new String[]{"Process ID", "Arrival Time", "Burst Time"});
        resultModel = readOnlyModel(usesPriority
                ? new String[]{"Process ID", "Arrival", "Burst", "Priority", "Start", "Completion",
                        "Turnaround", "Waiting", "Response"}
                : new String[]{"Process ID", "Arrival", "Burst", "Start", "Completion",
                        "Turnaround", "Waiting", "Response"});
        queueTable = new JTable(queueModel);
        queueTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JTable resultTable = new JTable(resultModel);
        styleTable(queueTable);
        styleTable(resultTable);

        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.add(Ui.moduleHeader(scheduler.getName() + " CPU Scheduling", owner, onBack, this),
                BorderLayout.NORTH);
        top.add(createInputRow(), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        JPanel queueSection = titled("Process Queue", new JScrollPane(queueTable));
        JPanel resultSection = titled("Scheduling Results", new JScrollPane(resultTable));
        resultSection.add(createMetricsPanel(), BorderLayout.SOUTH);

        JSplitPane tables = new JSplitPane(JSplitPane.VERTICAL_SPLIT, queueSection, resultSection);
        tables.setResizeWeight(0.4);
        tables.setBorder(null);
        add(tables, BorderLayout.CENTER);

        JScrollPane ganttScroll = new JScrollPane(ganttChart,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        JPanel ganttSection = titled("Gantt Chart (drawn to time scale)", ganttScroll);
        ganttSection.setPreferredSize(new Dimension(900, 175));
        add(ganttSection, BorderLayout.SOUTH);

        pidField.setText("1");
    }

   

    private JPanel createInputRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        row.setBorder(BorderFactory.createTitledBorder("Add Process"));

        row.add(new JLabel("PID:"));
        row.add(pidField);
        row.add(new JLabel("Arrival Time:"));
        row.add(arrivalField);
        row.add(new JLabel("Burst Time:"));
        row.add(burstField);
        if (usesPriority) {
            row.add(new JLabel("Priority (lower = higher):"));
            row.add(priorityField);
        }

        JButton add = Ui.button("Add Process", new Color(220, 200, 40));
        JButton remove = Ui.button("Remove Selected", new Color(150, 150, 150));
        JButton sample = Ui.button("Load Sample Data", new Color(150, 110, 200));
        JButton calculate = Ui.button("Calculate " + shortName(), new Color(60, 170, 90));
        JButton reset = Ui.button("Reset / Clear", new Color(80, 160, 220));

        add.addActionListener(e -> addProcess());
        remove.addActionListener(e -> removeSelected());
        sample.addActionListener(e -> loadSampleData());
        calculate.addActionListener(e -> calculate());
        reset.addActionListener(e -> resetAll());

        // Pressing Enter in any input field adds the process.
        pidField.addActionListener(e -> addProcess());
        arrivalField.addActionListener(e -> addProcess());
        burstField.addActionListener(e -> addProcess());
        priorityField.addActionListener(e -> addProcess());

        row.add(add);
        row.add(remove);
        row.add(sample);
        row.add(calculate);
        row.add(reset);
        return row;
    }

    private String shortName() {
        String name = scheduler.getName();
        int bracket = name.indexOf(" (");
        return bracket > 0 ? name.substring(0, bracket) : name;
    }

    private JPanel createMetricsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 4));
        JPanel metrics = new JPanel(new GridLayout(1, 5, 8, 0));
        metrics.setBorder(new EmptyBorder(6, 2, 2, 2));
        metrics.add(metric("Average Waiting Time", avgWaiting));
        metrics.add(metric("Average Turnaround Time", avgTurnaround));
        metrics.add(metric("Average Response Time", avgResponse));
        metrics.add(metric("CPU Utilization", cpuUtilization));
        metrics.add(metric("Throughput", throughput));
        wrapper.add(metrics, BorderLayout.CENTER);
        timeSummary.setForeground(new Color(80, 80, 80));
        timeSummary.setHorizontalAlignment(SwingConstants.CENTER);
        wrapper.add(timeSummary, BorderLayout.SOUTH);
        return wrapper;
    }

    private static JLabel metricValue() {
        JLabel label = new JLabel("-", SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 15));
        return label;
    }

    private static JPanel metric(String title, JLabel value) {
        JPanel panel = new JPanel(new BorderLayout(2, 2));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 205, 205)),
                new EmptyBorder(4, 3, 4, 3)));
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(value, BorderLayout.CENTER);
        return panel;
    }

    private static JPanel titled(String title, java.awt.Component content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private static DefaultTableModel readOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static void styleTable(JTable table) {
        table.setRowHeight(22);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
    }

    // ------------------------------------------------------------ actions

    /** Validates the input fields and adds one process to the queue table. */
    private void addProcess() {
        try {
            int pid = parsePid(pidField.getText());
            int arrival = Ui.parseInt(arrivalField.getText(), "Arrival Time",
                    0, CpuInputValidator.MAX_TIME_VALUE);
            int burst = Ui.parseInt(burstField.getText(), "Burst Time",
                    1, CpuInputValidator.MAX_TIME_VALUE);
            int priority = usesPriority
                    ? Ui.parseInt(priorityField.getText(), "Priority", 0, CpuInputValidator.MAX_PRIORITY)
                    : 0;

            for (int row = 0; row < queueModel.getRowCount(); row++) {
                if (pidAt(row) == pid) {
                    throw new IllegalArgumentException("PID P" + pid
                            + " is already in the queue. Each PID must be unique.");
                }
            }
            if (queueModel.getRowCount() >= CpuInputValidator.MAX_PROCESSES) {
                throw new IllegalArgumentException("A maximum of "
                        + CpuInputValidator.MAX_PROCESSES + " processes is supported.");
            }

            addRow(pid, arrival, burst, priority);
            clearResults();

            // Ready for the next process: suggest the next PID.
            pidField.setText(Integer.toString(nextPid()));
            arrivalField.setText("");
            burstField.setText("");
            priorityField.setText("");
            arrivalField.requestFocusInWindow();
        } catch (IllegalArgumentException ex) {
            Ui.showError(this, ex.getMessage());
        }
    }

    /** Accepts "3" or "P3" / "p3". */
    private int parsePid(String text) {
        String value = text == null ? "" : text.trim();
        if (value.length() > 1 && (value.charAt(0) == 'P' || value.charAt(0) == 'p')) {
            value = value.substring(1);
        }
        return Ui.parseInt(value, "PID", 1, CpuInputValidator.MAX_PID);
    }

    private void addRow(int pid, int arrival, int burst, int priority) {
        if (usesPriority) {
            queueModel.addRow(new Object[]{"P" + pid, arrival, burst, priority});
        } else {
            queueModel.addRow(new Object[]{"P" + pid, arrival, burst});
        }
    }

    private int pidAt(int row) {
        return Integer.parseInt(queueModel.getValueAt(row, 0).toString().substring(1));
    }

    private int nextPid() {
        int max = 0;
        for (int row = 0; row < queueModel.getRowCount(); row++) {
            max = Math.max(max, pidAt(row));
        }
        return max + 1;
    }

    private void removeSelected() {
        int[] rows = queueTable.getSelectedRows();
        if (rows.length == 0) {
            Ui.showError(this, "Select at least one process in the Process Queue to remove.");
            return;
        }
        // Remove from the bottom upward so earlier row indexes remain valid.
        for (int i = rows.length - 1; i >= 0; i--) {
            queueModel.removeRow(rows[i]);
        }
        clearResults();
        pidField.setText(Integer.toString(nextPid()));
    }

    private void loadSampleData() {
        queueModel.setRowCount(0);
        for (int[] p : sampleData) {
            addRow(p[0], p[1], p[2], p[3]);
        }
        clearResults();
        pidField.setText(Integer.toString(nextPid()));
    }

    private void resetAll() {
        queueModel.setRowCount(0);
        clearResults();
        pidField.setText("1");
        arrivalField.setText("");
        burstField.setText("");
        priorityField.setText("");
    }

    /** Builds fresh Process objects from the queue and runs the algorithm. */
    private void calculate() {
        if (queueModel.getRowCount() == 0) {
            Ui.showError(this, "The process queue is empty. Add at least one process "
                    + "(or click Load Sample Data) before calculating.");
            return;
        }
        List<Process> processes = new ArrayList<Process>();
        for (int row = 0; row < queueModel.getRowCount(); row++) {
            int pid = pidAt(row);
            int arrival = (Integer) queueModel.getValueAt(row, 1);
            int burst = (Integer) queueModel.getValueAt(row, 2);
            int priority = usesPriority ? (Integer) queueModel.getValueAt(row, 3) : 0;
            processes.add(new Process(pid, arrival, burst, priority));
        }

        try {
            showResults(scheduler.schedule(processes));
        } catch (IllegalArgumentException ex) {
            clearResults();
            Ui.showError(this, ex.getMessage());
        }
    }

    private void showResults(CpuScheduleResult result) {
        resultModel.setRowCount(0);
        for (Process p : result.getProcesses()) {
            if (usesPriority) {
                resultModel.addRow(new Object[]{"P" + p.getPid(), p.getArrivalTime(),
                        p.getBurstTime(), p.getPriority(), p.getStartTime(), p.getCompletionTime(),
                        p.getTurnaroundTime(), p.getWaitingTime(), p.getResponseTime()});
            } else {
                resultModel.addRow(new Object[]{"P" + p.getPid(), p.getArrivalTime(),
                        p.getBurstTime(), p.getStartTime(), p.getCompletionTime(),
                        p.getTurnaroundTime(), p.getWaitingTime(), p.getResponseTime()});
            }
        }

        avgWaiting.setText(Ui.format2(result.averageWaitingTime()));
        avgTurnaround.setText(Ui.format2(result.averageTurnaroundTime()));
        avgResponse.setText(Ui.format2(result.averageResponseTime()));
        cpuUtilization.setText(Ui.format2(result.cpuUtilization()) + " %");
        throughput.setText(String.format("%.4f processes/unit", result.throughput()));
        timeSummary.setText("Total time = " + result.getTotalTime()
                + "    Busy time = " + result.getBusyTime()
                + "    Idle time = " + result.getIdleTime()
                + "    Utilization = " + result.getBusyTime() + " / " + result.getTotalTime() + " x 100"
                + "    Throughput = " + result.getProcesses().size() + " / " + result.getTotalTime());
        ganttChart.setSchedule(result.getGantt(), result.getTotalTime());
    }

    private void clearResults() {
        resultModel.setRowCount(0);
        avgWaiting.setText("-");
        avgTurnaround.setText("-");
        avgResponse.setText("-");
        cpuUtilization.setText("-");
        throughput.setText("-");
        timeSummary.setText(" ");
        ganttChart.clear();
    }
}
