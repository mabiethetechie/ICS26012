package cpu;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * FCFSScheduler.java
 * Owner: Semana, Frincezz Aimber Joyce  (FCFS - CPU Scheduling)
 *
 * First-Come First-Served (non-preemptive).
 * The process that arrives first runs first, until it finishes.
 * Ties in arrival time go to the lower PID (project convention 4.3).
 *
 * This class only does the computing. It never prints or reads input,
 * so it can be tested alone and plugged into the full program.
 *
 * Integration changes: uses the shared Process / GanttSegment classes and
 * returns a CpuScheduleResult (averages are computed there). The FCFS logic
 * itself (sort, idle gap, run to completion) is unchanged.
 */
public class FCFSScheduler implements CpuScheduler {

    @Override
    public String getName() {
        return "FCFS";
    }

    @Override
    public boolean usesPriority() {
        return false;
    }

    /** Runs FCFS on the given processes and returns all results. */
    @Override
    public CpuScheduleResult schedule(List<Process> input) {
        CpuInputValidator.validate(input, false);

        List<Process> processes = new ArrayList<Process>(input);
        List<GanttSegment> gantt = new ArrayList<GanttSegment>();
        int busyTime = 0;

        // Step 1: order by arrival time, then by PID.
        processes.sort(Comparator.comparingInt(Process::getArrivalTime)
                                 .thenComparingInt(Process::getPid));

        // Step 2: serve the processes one at a time.
        int clock = 0;
        for (Process p : processes) {

            // If nobody has arrived yet, the CPU waits (idle).
            if (clock < p.getArrivalTime()) {
                gantt.add(new GanttSegment(GanttSegment.IDLE, clock, p.getArrivalTime()));
                clock = p.getArrivalTime();
            }

            // Run the process from start to finish.
            int startTime = clock;
            int completionTime = clock + p.getBurstTime();
            gantt.add(new GanttSegment("P" + p.getPid(), startTime, completionTime));

            // Turnaround, waiting and response are computed by Process
            // using the project formulas.
            p.setSchedulingResults(startTime, completionTime);

            busyTime += p.getBurstTime();
            clock = completionTime;
        }

        return new CpuScheduleResult(getName(), processes, gantt, clock, busyTime);
    }
}
