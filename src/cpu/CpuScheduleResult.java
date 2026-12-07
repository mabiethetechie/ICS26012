package cpu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Result of one CPU scheduling run. The GUI only reads from this class.
 *
 * The averages, CPU utilization and throughput are calculated HERE, so every
 * CPU algorithm uses exactly the same formulas (ICS26012 section 4.3):
 *   Utilization = busy time / total time x 100
 *   Throughput  = number of processes / total time
 * "Total time" is the completion time of the last process, counted from 0,
 * so idle time at the start or in between is included.
 *
 * (These methods were previously copied in both FCFSScheduler and
 * PriorityScheduler; the formulas are unchanged.)
 */
public final class CpuScheduleResult {

    private final String algorithmName;
    private final List<Process> processes;   // sorted by PID for the table
    private final List<GanttSegment> gantt;
    private final int totalTime;
    private final int busyTime;

    public CpuScheduleResult(String algorithmName, List<Process> processes,
                             List<GanttSegment> gantt, int totalTime, int busyTime) {
        this.algorithmName = algorithmName;
        List<Process> sorted = new ArrayList<Process>(processes);
        sorted.sort(Comparator.comparingInt(Process::getPid));
        this.processes = Collections.unmodifiableList(sorted);
        this.gantt = Collections.unmodifiableList(new ArrayList<GanttSegment>(gantt));
        this.totalTime = totalTime;
        this.busyTime = busyTime;
    }

    public String getAlgorithmName() { return algorithmName; }
    public List<Process> getProcesses() { return processes; }
    public List<GanttSegment> getGantt() { return gantt; }
    public int getTotalTime() { return totalTime; }
    public int getBusyTime() { return busyTime; }
    public int getIdleTime() { return totalTime - busyTime; }

    public double averageWaitingTime() {
        if (processes.isEmpty()) return 0.0;
        double total = 0.0;
        for (Process p : processes) total += p.getWaitingTime();
        return total / processes.size();
    }

    public double averageTurnaroundTime() {
        if (processes.isEmpty()) return 0.0;
        double total = 0.0;
        for (Process p : processes) total += p.getTurnaroundTime();
        return total / processes.size();
    }

    public double averageResponseTime() {
        if (processes.isEmpty()) return 0.0;
        double total = 0.0;
        for (Process p : processes) total += p.getResponseTime();
        return total / processes.size();
    }

    public double averageCompletionTime() {
        if (processes.isEmpty()) return 0.0;
        double total = 0.0;
        for (Process p : processes) total += p.getCompletionTime();
        return total / processes.size();
    }

    /** CPU utilization = busy time / total time x 100 */
    public double cpuUtilization() {
        if (totalTime == 0) return 0.0;
        return (double) busyTime / totalTime * 100.0;
    }

    /** Throughput = number of processes / total time */
    public double throughput() {
        if (totalTime == 0) return 0.0;
        return (double) processes.size() / totalTime;
    }
}
