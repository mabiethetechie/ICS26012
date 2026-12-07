package cpu;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Owner: Agcanas, James Matthew
 * Implements Non-Preemptive Priority CPU Scheduling.
 * Lower priority values represent higher scheduling priority. No aging.
 *
 * Integration changes: uses the shared Process / GanttSegment classes,
 * input checks moved to CpuInputValidator, and the metrics moved to
 * CpuScheduleResult. The selection and idle logic is unchanged.
 */
public class PriorityScheduler implements CpuScheduler {

    // Lower number means higher priority. Equal priorities are resolved by
    // earlier arrival time, then by lower PID for deterministic scheduling.
    private static final Comparator<Process> READY_ORDER =
            Comparator.comparingInt(Process::getPriority)
                    .thenComparingInt(Process::getArrivalTime)
                    .thenComparingInt(Process::getPid);

    private List<GanttSegment> gantt = new ArrayList<GanttSegment>();

    @Override
    public String getName() {
        return "Priority (Non-Preemptive)";
    }

    @Override
    public boolean usesPriority() {
        return true;
    }

    /** Runs the non-preemptive priority scheduling algorithm. */
    @Override
    public CpuScheduleResult schedule(List<Process> input) {
        CpuInputValidator.validate(input, true);

        List<Process> processes = new ArrayList<Process>(input);
        gantt = new ArrayList<GanttSegment>();
        int busyTime = 0;

        // Only processes in this list have not yet received CPU time.
        List<Process> notYetScheduled = new ArrayList<Process>(processes);
        int clock = 0;

        while (!notYetScheduled.isEmpty()) {
            Process selected = findBestReady(notYetScheduled, clock);

            if (selected == null) {
                // No process is ready. Jump directly to the next arrival and
                // preserve the entire waiting interval as one Idle Gantt segment.
                int nextArrivalTime = findNextArrival(notYetScheduled);
                addSegment(GanttSegment.IDLE, clock, nextArrivalTime);
                clock = nextArrivalTime;
                continue;
            }

            // Non-preemptive rule: after selection, this process owns the CPU
            // for its complete burst, even if a higher-priority process arrives.
            int startTime = clock;
            int completionTime = clock + selected.getBurstTime();

            addSegment("P" + selected.getPid(), startTime, completionTime);
            busyTime += selected.getBurstTime();
            clock = completionTime;

            selected.setSchedulingResults(startTime, completionTime);
            notYetScheduled.remove(selected);
        }

        return new CpuScheduleResult(getName(), processes, gantt, clock, busyTime);
    }

    /** Selects the highest-priority process among those already arrived. */
    private Process findBestReady(List<Process> candidates, int clock) {
        Process best = null;

        for (Process process : candidates) {
            if (process.getArrivalTime() <= clock
                    && (best == null || READY_ORDER.compare(process, best) < 0)) {
                best = process;
            }
        }
        return best;
    }

    private int findNextArrival(List<Process> candidates) {
        int nextArrival = Integer.MAX_VALUE;
        for (Process process : candidates) {
            nextArrival = Math.min(nextArrival, process.getArrivalTime());
        }
        return nextArrival;
    }

    /** Adds a segment and combines it with the previous one when labels match. */
    private void addSegment(String label, int start, int end) {
        if (end <= start) {
            return;
        }

        if (!gantt.isEmpty()) {
            GanttSegment previous = gantt.get(gantt.size() - 1);
            if (previous.getLabel().equals(label) && previous.getEnd() == start) {
                gantt.set(gantt.size() - 1,
                        new GanttSegment(label, previous.getStart(), end));
                return;
            }
        }
        gantt.add(new GanttSegment(label, start, end));
    }
}
