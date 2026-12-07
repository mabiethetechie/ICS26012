package cpu;

/**
 * One block of the Gantt chart: a continuous CPU interval occupied by a
 * process (label "P1", "P2", ...) or by the CPU being idle (label "Idle").
 *
 * Shared by all CPU modules. FCFSScheduler and PriorityScheduler each had an
 * identical nested Segment class; it now lives here once.
 */
public class GanttSegment {
    public static final String IDLE = "Idle";

    private final String label;
    private final int start;
    private final int end;

    public GanttSegment(String label, int start, int end) {
        this.label = label;
        this.start = start;
        this.end = end;
    }

    public String getLabel() {
        return label;
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    public boolean isIdle() {
        return IDLE.equals(label);
    }
}
