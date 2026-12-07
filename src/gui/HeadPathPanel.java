package gui;

import disk.DiskScheduleResult;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.Scrollable;

/**
 * Graph of the disk head's path, in the style of the C-LOOK reference screen:
 * cylinder numbers run across the top (0 to N-1), and each step is one row
 * lower. Points are joined by arrows labelled with the distance moved.
 * A trip to the physical end of the disk with no request there (SCAN) is
 * drawn in orange and marked "disk end".
 */
class HeadPathPanel extends JPanel implements Scrollable {
    private static final int LEFT = 90;
    private static final int RIGHT = 40;
    private static final int AXIS_Y = 40;
    private static final int FIRST_ROW_Y = 85;
    private static final int ROW_HEIGHT = 46;

    private static final Color REQUEST_COLOR = new Color(30, 120, 230);
    private static final Color START_COLOR = new Color(20, 170, 60);
    private static final Color BOUNDARY_COLOR = new Color(235, 140, 20);

    private DiskScheduleResult result;

    HeadPathPanel() {
        setBackground(Color.WHITE);
    }

    void setResult(DiskScheduleResult result) {
        this.result = result;
        revalidate();
        repaint();
        scrollRectToVisible(new Rectangle(0, 0, 1, 1));
    }

    void clear() {
        setResult(null);
    }

    @Override
    public Dimension getPreferredSize() {
        int rows = result == null ? 4 : result.getPath().size();
        return new Dimension(500, FIRST_ROW_Y + rows * ROW_HEIGHT);
    }

    // Always as wide as the visible area; scroll only vertically.
    @Override public Dimension getPreferredScrollableViewportSize() { return new Dimension(500, 400); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 20; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height - 40; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }

    private int xOf(int cylinder) {
        int maxCylinder = Math.max(1, result.getDiskSize() - 1);
        int usable = Math.max(50, getWidth() - LEFT - RIGHT);
        return LEFT + (int) Math.round((double) cylinder * usable / maxCylinder);
    }

    private static int yOf(int row) {
        return FIRST_ROW_Y + row * ROW_HEIGHT;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (result == null) {
            g2.setColor(new Color(115, 115, 115));
            g2.setFont(new Font("SansSerif", Font.ITALIC, 13));
            g2.drawString("No result yet. Enter the inputs and click Calculate.", 20, 60);
            g2.dispose();
            return;
        }

        drawAxis(g2);
        drawPath(g2);
        g2.dispose();
    }

    /** Cylinder scale across the top, always showing 0 and N-1. */
    private void drawAxis(Graphics2D g2) {
        int maxCylinder = result.getDiskSize() - 1;
        g2.setColor(new Color(90, 90, 90));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString("Cylinder", 10, AXIS_Y + 4);
        g2.drawLine(xOf(0), AXIS_Y, xOf(maxCylinder), AXIS_Y);

        int interval = niceInterval(maxCylinder);
        int lastLabelEnd = Integer.MIN_VALUE;
        for (int c = 0; c <= maxCylinder; c += interval) {
            lastLabelEnd = tick(g2, fm, c, lastLabelEnd, maxCylinder);
        }
        if (maxCylinder % interval != 0) {
            tick(g2, fm, maxCylinder, Integer.MIN_VALUE, maxCylinder);
        }
    }

    private int tick(Graphics2D g2, FontMetrics fm, int cylinder, int lastLabelEnd, int maxCylinder) {
        int x = xOf(cylinder);
        g2.setColor(new Color(235, 235, 235));
        g2.drawLine(x, AXIS_Y, x, getHeight());
        g2.setColor(new Color(90, 90, 90));
        g2.drawLine(x, AXIS_Y - 4, x, AXIS_Y + 4);
        String label = Integer.toString(cylinder);
        int left = x - fm.stringWidth(label) / 2;
        // Skip a regular tick label that would collide with the N-1 label.
        if (cylinder != maxCylinder && xOf(maxCylinder) - x < fm.stringWidth(label) + 14) {
            return lastLabelEnd;
        }
        if (left > lastLabelEnd + 4) {
            g2.drawString(label, left, AXIS_Y - 8);
            return left + fm.stringWidth(label);
        }
        return lastLabelEnd;
    }

    private static int niceInterval(int max) {
        double rough = Math.max(1.0, max / 8.0);
        double magnitude = Math.pow(10, Math.floor(Math.log10(rough)));
        double n = rough / magnitude;
        if (n <= 1) return (int) magnitude;
        if (n <= 2) return (int) (2 * magnitude);
        if (n <= 5) return (int) (5 * magnitude);
        return (int) (10 * magnitude);
    }

    private void drawPath(Graphics2D g2) {
        List<Integer> path = result.getPath();
        List<DiskScheduleResult.Step> steps = result.getSteps();

        // Lines and distance labels first, so the points are drawn on top.
        for (int i = 0; i < steps.size(); i++) {
            DiskScheduleResult.Step step = steps.get(i);
            int x1 = xOf(step.getFrom());
            int y1 = yOf(i);
            int x2 = xOf(step.getTo());
            int y2 = yOf(i + 1);
            g2.setColor(step.isRequestServed() ? new Color(90, 90, 90) : BOUNDARY_COLOR);
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawLine(x1, y1, x2, y2);
            drawArrowHead(g2, x1, y1, x2, y2);

            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.setColor(new Color(190, 40, 40));
            String distance = step.getDistance() + (step.getDistance() == 1 ? " track" : " tracks");
            int mx = (x1 + x2) / 2 + 8;
            int my = (y1 + y2) / 2 + 4;
            g2.drawString(distance, Math.min(mx, getWidth() - g2.getFontMetrics().stringWidth(distance) - 4), my);
        }

        // Points, row labels and cylinder numbers.
        for (int i = 0; i < path.size(); i++) {
            int x = xOf(path.get(i));
            int y = yOf(i);
            boolean boundary = i > 0 && !steps.get(i - 1).isRequestServed();
            Color color = i == 0 ? START_COLOR : boundary ? BOUNDARY_COLOR : REQUEST_COLOR;

            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.setColor(i == 0 ? START_COLOR : Color.BLACK);
            g2.drawString(i == 0 ? "START" : "Step " + i, 10, y + 5);

            g2.setColor(color);
            g2.fillOval(x - 6, y - 6, 12, 12);

            g2.setColor(Color.BLACK);
            String label = path.get(i) + (boundary ? " (disk end)" : "");
            FontMetrics fm = g2.getFontMetrics();
            int lx = Math.max(LEFT - 20, Math.min(x - fm.stringWidth(label) / 2,
                    getWidth() - fm.stringWidth(label) - 4));
            g2.drawString(label, lx, y - 10);
        }
    }

    private void drawArrowHead(Graphics2D g2, int x1, int y1, int x2, int y2) {
        double angle = Math.atan2(y2 - y1, x2 - x1);
        // Stop the arrow at the edge of the target point.
        int tipX = (int) Math.round(x2 - 7 * Math.cos(angle));
        int tipY = (int) Math.round(y2 - 7 * Math.sin(angle));
        int size = 8;
        int[] xs = {tipX,
                (int) Math.round(tipX - size * Math.cos(angle - Math.PI / 7)),
                (int) Math.round(tipX - size * Math.cos(angle + Math.PI / 7))};
        int[] ys = {tipY,
                (int) Math.round(tipY - size * Math.sin(angle - Math.PI / 7)),
                (int) Math.round(tipY - size * Math.sin(angle + Math.PI / 7))};
        g2.fillPolygon(xs, ys, 3);
    }
}
