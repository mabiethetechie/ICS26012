package gui;

import cpu.GanttSegment;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.Scrollable;

/**
 * Owner: Agcanas, James Matthew
 * (originally the GanttChartPanel inside PriorityFrame; now shared by all CPU modules)
 *
 * Draws process blocks and idle intervals on a horizontal time scale.
 * Block widths are proportional to their duration. The time of every block
 * boundary is written under the chart (on a second row if labels would
 * overlap), plus a light grid at regular intervals.
 */
class GanttChartPanel extends JPanel implements Scrollable {
    private static final int LEFT_MARGIN = 30;
    private static final int RIGHT_MARGIN = 30;
    private static final int BLOCK_TOP = 18;
    private static final int BLOCK_HEIGHT = 46;
    private static final int AXIS_Y = BLOCK_TOP + BLOCK_HEIGHT;
    private static final int HEIGHT = 125;

    private List<GanttSegment> segments = new ArrayList<GanttSegment>();
    private int totalTime;
    private boolean hasSchedule;

    GanttChartPanel() {
        setBackground(Color.WHITE);
        setOpaque(true);
    }

    void setSchedule(List<GanttSegment> newSegments, int newTotalTime) {
        segments = new ArrayList<GanttSegment>(newSegments);
        totalTime = newTotalTime;
        hasSchedule = true;
        revalidate();
        repaint();
    }

    void clear() {
        segments.clear();
        totalTime = 0;
        hasSchedule = false;
        revalidate();
        repaint();
    }

    /** Minimum pixels per time unit, so long schedules scroll instead of squeezing. */
    private double minimumPixelsPerUnit() {
        if (totalTime <= 20) return 36.0;
        if (totalTime <= 50) return 18.0;
        if (totalTime <= 100) return 10.0;
        if (totalTime <= 250) return 5.0;
        if (totalTime <= 1000) return 2.0;
        return Math.min(2.0, 24000.0 / totalTime);
    }

    /** Actual scale: stretch to fill the visible width when the chart is short. */
    private double pixelsPerUnit() {
        double scale = minimumPixelsPerUnit();
        int available = getWidth() - LEFT_MARGIN - RIGHT_MARGIN;
        if (totalTime > 0 && totalTime * scale < available) {
            scale = (double) available / totalTime;
        }
        return scale;
    }

    @Override
    public Dimension getPreferredSize() {
        if (!hasSchedule || totalTime <= 0) {
            return new Dimension(600, HEIGHT);
        }
        int width = LEFT_MARGIN + RIGHT_MARGIN
                + (int) Math.ceil(totalTime * minimumPixelsPerUnit());
        return new Dimension(Math.min(26000, width), HEIGHT);
    }

    // ----- Scrollable: fill the viewport width unless the chart is wider -----

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 20;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return visibleRect.width - 40;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return getParent() instanceof JViewport
                && getParent().getWidth() > getPreferredSize().width;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return true;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (!hasSchedule || segments.isEmpty()) {
            g2.setColor(new Color(115, 115, 115));
            g2.setFont(new Font("SansSerif", Font.ITALIC, 13));
            g2.drawString("No schedule yet. Add processes and click Calculate.", 20, 60);
            g2.dispose();
            return;
        }

        double scale = pixelsPerUnit();
        drawGrid(g2, scale);
        drawSegments(g2, scale);
        drawBoundaryTimes(g2, scale);
        g2.dispose();
    }

    private int xOf(int time, double scale) {
        return LEFT_MARGIN + (int) Math.round(time * scale);
    }

    /** Light vertical lines at regular intervals so the scale is visible. */
    private void drawGrid(Graphics2D g2, double scale) {
        int interval = chooseTickInterval(totalTime);
        g2.setColor(new Color(232, 232, 232));
        for (long time = 0; time <= totalTime; time += interval) {
            int x = xOf((int) time, scale);
            g2.drawLine(x, BLOCK_TOP - 6, x, AXIS_Y + 4);
        }
    }

    private int chooseTickInterval(int maximumTime) {
        double roughInterval = Math.max(1.0, maximumTime / 12.0);
        double magnitude = Math.pow(10.0, Math.floor(Math.log10(roughInterval)));
        double normalized = roughInterval / magnitude;

        if (normalized <= 1.0) return (int) magnitude;
        if (normalized <= 2.0) return (int) (2.0 * magnitude);
        if (normalized <= 5.0) return (int) (5.0 * magnitude);
        return (int) (10.0 * magnitude);
    }

    private void drawSegments(Graphics2D g2, double scale) {
        for (GanttSegment segment : segments) {
            int x = xOf(segment.getStart(), scale);
            int endX = xOf(segment.getEnd(), scale);
            int width = Math.max(1, endX - x);

            g2.setColor(segmentColor(segment));
            g2.fillRect(x, BLOCK_TOP, width, BLOCK_HEIGHT);
            g2.setColor(new Color(60, 60, 60));
            g2.drawRect(x, BLOCK_TOP, width, BLOCK_HEIGHT);

            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            String label = segment.getLabel();
            FontMetrics fm = g2.getFontMetrics();
            if (fm.stringWidth(label) + 4 < width) {
                g2.setColor(segment.isIdle() ? new Color(110, 110, 110) : Color.BLACK);
                g2.drawString(label, x + (width - fm.stringWidth(label)) / 2,
                        BLOCK_TOP + BLOCK_HEIGHT / 2 + 5);
            }
        }
    }

    /**
     * Writes the time under every block boundary (0, end of each block).
     * If a label would overlap the previous one on the first row, it goes on
     * a second row, so no boundary time is ever hidden.
     */
    private void drawBoundaryTimes(Graphics2D g2, double scale) {
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();
        int[] rowEnd = {Integer.MIN_VALUE, Integer.MIN_VALUE};

        List<Integer> times = new ArrayList<Integer>();
        times.add(segments.get(0).getStart());
        for (GanttSegment s : segments) times.add(s.getEnd());

        for (int time : times) {
            int x = xOf(time, scale);
            String text = Integer.toString(time);
            int left = x - fm.stringWidth(text) / 2;
            int row = left > rowEnd[0] + 3 ? 0 : 1;
            int y = AXIS_Y + 16 + row * 14;
            g2.setColor(new Color(120, 120, 120));
            g2.drawLine(x, AXIS_Y, x, y - 10);
            g2.setColor(Color.BLACK);
            g2.drawString(text, left, y);
            rowEnd[row] = left + fm.stringWidth(text);
        }

        g2.setColor(new Color(100, 100, 100));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.drawString("Time units (CPU idle shown in grey)", LEFT_MARGIN, AXIS_Y + 50);
    }

    private Color segmentColor(GanttSegment segment) {
        if (segment.isIdle()) {
            return new Color(225, 228, 233);
        }
        try {
            int pid = Integer.parseInt(segment.getLabel().substring(1));
            float hue = (pid * 0.173f) % 1.0f;
            return Color.getHSBColor(hue, 0.45f, 0.97f);
        } catch (RuntimeException exception) {
            return new Color(220, 230, 245);
        }
    }
}
