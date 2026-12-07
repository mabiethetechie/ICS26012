package cpu;

/**
 * Owner: Agcanas, James Matthew
 * (originally PRIO/Process.java; now shared by every CPU scheduling module)
 *
 * Represents a process and stores its scheduling information and results.
 * FCFS simply leaves the priority at 0 because it does not use it.
 *
 * Formulas (ICS26012 section 4.3):
 *   Turnaround = Completion - Arrival
 *   Waiting    = Turnaround - Burst
 *   Response   = First CPU time - Arrival
 */
public class Process {
    private final int pid;
    private final int arrivalTime;
    private final int burstTime;
    private final int priority;

    private int startTime = -1;
    private int completionTime;
    private int turnaroundTime;
    private int waitingTime;
    private int responseTime;

    public Process(int pid, int arrivalTime, int burstTime) {
        this(pid, arrivalTime, burstTime, 0);
    }

    public Process(int pid, int arrivalTime, int burstTime, int priority) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
    }

    void resetMetrics() {
        startTime = -1;
        completionTime = 0;
        turnaroundTime = 0;
        waitingTime = 0;
        responseTime = 0;
    }

    /** Stores the results of a non-preemptive run (one start, one completion). */
    void setSchedulingResults(int startTime, int completionTime) {
        this.startTime = startTime;
        this.completionTime = completionTime;
        this.turnaroundTime = completionTime - arrivalTime;
        this.waitingTime = turnaroundTime - burstTime;
        this.responseTime = startTime - arrivalTime;
    }

    public int getPid() {
        return pid;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public int getBurstTime() {
        return burstTime;
    }

    public int getPriority() {
        return priority;
    }

    public int getStartTime() {
        return startTime;
    }

    public int getCompletionTime() {
        return completionTime;
    }

    public int getTurnaroundTime() {
        return turnaroundTime;
    }

    public int getWaitingTime() {
        return waitingTime;
    }

    public int getResponseTime() {
        return responseTime;
    }
}
