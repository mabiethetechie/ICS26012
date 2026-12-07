package cpu;

import java.util.List;

/**
 * Shared interface for every CPU scheduling module (ICS26012 section 4.4).
 * The GUI only knows this interface, so each member's algorithm plugs in
 * without changing the GUI. Mirrors the DiskScheduler interface.
 */
public interface CpuScheduler {

    /** Name shown in the menu and on the module screen, e.g. "FCFS". */
    String getName();

    /** True if the algorithm needs a priority value for each process. */
    boolean usesPriority();

    /**
     * Runs the algorithm on the given processes.
     *
     * @param processes the processes to schedule (any order)
     * @return the complete result (Gantt chart, per-process times, metrics)
     * @throws IllegalArgumentException if the input is invalid
     */
    CpuScheduleResult schedule(List<Process> processes);
}
