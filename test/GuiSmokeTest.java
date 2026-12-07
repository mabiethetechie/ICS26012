import gui.MainApp;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Drives the real GUI by clicking its buttons (run under a display or Xvfb).
 * Checks that bad input shows an error dialog instead of crashing, and saves
 * screenshots of each screen to the folder given as the first argument.
 */
public class GuiSmokeTest {
    static JFrame frame;
    static File outDir;
    static int failures = 0;
    static final List<Throwable> uncaught = new ArrayList<Throwable>();

    public static void main(String[] args) throws Exception {
        outDir = new File(args.length > 0 ? args[0] : "screens");
        outDir.mkdirs();
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> uncaught.add(e));

        SwingUtilities.invokeAndWait(() -> {
            frame = new MainApp();
            frame.setVisible(true);
        });
        pause();
        shot("01_main_menu");

        // ---------------- FCFS ----------------
        click("FCFS - CPU");
        click("Load Sample Data");
        click("Calculate FCFS");
        expectNoDialog("FCFS sample calculate");
        shot("02_fcfs_sample");
        System.out.println("FCFS metrics: " + labelsContaining("Total time"));
        typeCpu("", "0", "3");  expectError("FCFS empty PID");          // pid field cleared
        typeCpu("9", "-2", "3"); expectError("FCFS negative arrival");
        typeCpu("9", "abc", "3"); expectError("FCFS non-numeric arrival");
        typeCpu("9", "1", "0");  expectError("FCFS zero burst");
        typeCpu("1", "1", "2");  expectError("FCFS duplicate PID");
        typeCpu("P9", "3", "2"); expectNoDialog("FCFS add P9 accepted");
        click("Reset / Clear");
        click("Calculate FCFS"); expectError("FCFS empty queue calculate");
        // 12 processes typed one by one, with simultaneous arrivals.
        for (int i = 1; i <= 12; i++) typeCpu(String.valueOf(i), String.valueOf((i / 3) * 4), String.valueOf(1 + i % 4));
        expectNoDialog("FCFS 12 adds");
        click("Calculate FCFS"); expectNoDialog("FCFS 12 calculate");
        shot("03_fcfs_12_processes");
        click("< Back to Main Menu");
        shot("04_back_to_menu");

        // ---------------- Priority ----------------
        click("Priority (Non-Preemptive) - CPU");
        click("Load Sample Data");
        click("Calculate Priority");
        expectNoDialog("PRIO sample calculate");
        shot("05_priority_sample");
        System.out.println("PRIO metrics: " + labelsContaining("Total time"));
        typeCpu("20", "0", "3", "");   expectError("PRIO empty priority");
        typeCpu("20", "0", "3", "-1"); expectError("PRIO negative priority");
        typeCpu("20", "0", "3", "x");  expectError("PRIO non-numeric priority");
        click("< Back to Main Menu");

        // ---------------- SCAN ----------------
        click("SCAN - DISK");
        click("Load Sample Data");
        click("Calculate");
        expectNoDialog("SCAN sample calculate");
        shot("06_scan_sample");
        System.out.println("SCAN result: " + labelsContaining("cylinders"));
        disk("200", "53", "98, 183, x, 5");   expectError("SCAN non-numeric request");
        disk("200", "53", "98, 250");         expectError("SCAN request out of range");
        disk("200", "53", "-4");              expectError("SCAN negative request");
        disk("200", "", "5");                 expectError("SCAN empty head");
        disk("200", "200", "5");              expectError("SCAN head = N");
        disk("-5", "1", "5");                 expectError("SCAN negative disk size");
        disk("200", "53", "   ");             expectError("SCAN empty queue");
        disk("200", "0", "0 0 199 199 100");  expectNoDialog("SCAN boundary + duplicates");
        shot("07_scan_boundaries");
        click("< Back to Main Menu");

        // ---------------- LOOK ----------------
        click("LOOK - DISK");
        click("Load Sample Data");
        click("Calculate");
        expectNoDialog("LOOK sample calculate");
        shot("08_look_sample");
        System.out.println("LOOK result: " + labelsContaining("cylinders"));
        disk("200", "100", "176 79 34 60 92 11 41 114 5 190 150 120 45 66 88 130 160 21 2 199 99 101");
        selectDown();
        click("Calculate");
        expectNoDialog("LOOK 22 requests");
        shot("09_look_22_requests_down");
        System.out.println("LOOK 22 result: " + labelsContaining("cylinders"));
        click("Reset / Clear");
        click("< Back to Main Menu");

        // ---------------- About ----------------
        SwingUtilities.invokeLater(() -> findButton(frame, "About").doClick());
        pause();
        JDialog about = openDialog();
        if (about == null) { failures++; System.out.println("FAIL  About dialog did not open"); }
        else { shotWindow(about, "10_about"); about.dispose(); System.out.println("PASS  About dialog"); }

        if (!uncaught.isEmpty()) {
            failures++;
            for (Throwable t : uncaught) t.printStackTrace();
        }
        System.out.println(failures == 0 ? "GUI SMOKE TEST: ALL PASSED" : "GUI SMOKE TEST FAILURES: " + failures);
        System.exit(failures == 0 ? 0 : 1);
    }

    // ------------------------------------------------------------ helpers

    static void pause() throws Exception {
        Thread.sleep(350);
        SwingUtilities.invokeAndWait(() -> { });
    }

    static Container visibleCard() {
        Container cards = (Container) frame.getContentPane();
        for (Component c : cards.getComponents()) if (c.isVisible()) return (Container) c;
        return cards;
    }

    static void click(String text) throws Exception {
        SwingUtilities.invokeLater(() -> {
            AbstractButton b = findButton(visibleCard(), text);
            if (b == null) throw new IllegalStateException("No button " + text);
            b.doClick();
        });
        pause();
    }

    static AbstractButton findButton(Container root, String text) {
        for (Component c : all(root)) {
            if (c instanceof AbstractButton && c.isShowing() && text.equals(((AbstractButton) c).getText())) {
                return (AbstractButton) c;
            }
        }
        return null;
    }

    static List<Component> all(Container root) {
        List<Component> list = new ArrayList<Component>();
        for (Component c : root.getComponents()) {
            list.add(c);
            if (c instanceof Container) list.addAll(all((Container) c));
        }
        return list;
    }

    static List<JTextField> fields() {
        List<JTextField> list = new ArrayList<JTextField>();
        for (Component c : all(visibleCard())) if (c instanceof JTextField && c.isShowing()) list.add((JTextField) c);
        return list;
    }

    /** Fills the Add Process row and clicks Add Process. */
    static void typeCpu(String... values) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            List<JTextField> f = fields();
            for (int i = 0; i < values.length; i++) f.get(i).setText(values[i]);
        });
        click("Add Process");
    }

    static void disk(String size, String head, String requests) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            List<JTextField> f = fields();
            f.get(0).setText(size);
            f.get(1).setText(head);
            for (Component c : all(visibleCard())) if (c instanceof JTextArea) ((JTextArea) c).setText(requests);
        });
        click("Calculate");
    }

    static void selectDown() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for (Component c : all(visibleCard())) if (c instanceof JComboBox) ((JComboBox<?>) c).setSelectedIndex(1);
        });
    }

    static JDialog openDialog() {
        for (Window w : Window.getWindows()) {
            if (w instanceof JDialog && w.isShowing() && ((Dialog) w).isModal()) return (JDialog) w;
        }
        return null;
    }

    static void expectError(String name) throws Exception {
        JDialog d = openDialog();
        if (d == null) {
            failures++;
            System.out.println("FAIL  " + name + " (no error dialog)");
            return;
        }
        String message = "";
        for (Component c : all(d.getContentPane())) {
            if (c instanceof JOptionPane) message = String.valueOf(((JOptionPane) c).getMessage());
        }
        System.out.println("PASS  " + name + "  -> [" + d.getTitle() + "] " + message);
        if (name.equals("SCAN request out of range")) shotWindow(d, "11_error_dialog_example");
        SwingUtilities.invokeAndWait(d::dispose);
        pause();
    }

    static void expectNoDialog(String name) {
        JDialog d = openDialog();
        if (d != null) {
            failures++;
            System.out.println("FAIL  " + name + " (unexpected dialog: " + d.getTitle() + ")");
            d.dispose();
        } else {
            System.out.println("PASS  " + name);
        }
    }

    static String labelsContaining(String text) {
        StringBuilder sb = new StringBuilder();
        for (Component c : all(visibleCard())) {
            if (c instanceof JLabel && ((JLabel) c).getText() != null && ((JLabel) c).getText().contains(text)) {
                sb.append("\n    ").append(((JLabel) c).getText().replaceAll("<[^>]+>", "").replace("&gt;", ">"));
            }
        }
        for (Component c : all(visibleCard())) {
            if (c instanceof JTable && ((JTable) c).getRowCount() > 0 && ((JTable) c).getColumnCount() >= 8) {
                JTable t = (JTable) c;
                for (int r = 0; r < t.getRowCount(); r++) {
                    sb.append("\n    ");
                    for (int col = 0; col < t.getColumnCount(); col++) sb.append(t.getValueAt(r, col)).append('\t');
                }
            }
        }
        return sb.toString();
    }

    static void shot(String name) throws Exception {
        shotWindow(frame, name);
    }

    static void shotWindow(Window w, String name) throws Exception {
        // Real screen capture, so the picture is exactly what the user sees.
        Thread.sleep(250);
        java.awt.Rectangle bounds = w.getBounds();
        BufferedImage img = new java.awt.Robot().createScreenCapture(bounds);
        ImageIO.write(img, "png", new File(outDir, name + ".png"));
    }
}
