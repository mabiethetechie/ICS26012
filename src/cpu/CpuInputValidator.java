package cpu;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Input limits and checks shared by all CPU modules.
 * Taken from PriorityScheduler.validateProcesses() (James Matthew A. Agcanas)
 * so FCFS gets the same protection instead of a copy of the code.
 */
public final class CpuInputValidator {
    public static final int MAX_PROCESSES = 100;
    public static final int MAX_PID = 999999;
    public static final int MAX_TIME_VALUE = 1000000;
    public static final int MAX_PRIORITY = 999999;

    private CpuInputValidator() {
    }

    /**
     * Throws IllegalArgumentException with a clear message if anything is wrong.
     * Also clears old results so a process list can be scheduled again.
     */
    public static void validate(List<Process> processes, boolean checkPriority) {
        if (processes == null || processes.isEmpty()) {
            throw new IllegalArgumentException("Enter at least one process before scheduling.");
        }
        if (processes.size() > MAX_PROCESSES) {
            throw new IllegalArgumentException(
                    "A maximum of " + MAX_PROCESSES + " processes is supported.");
        }

        Set<Integer> usedPids = new HashSet<Integer>();
        for (Process process : processes) {
            if (process == null) {
                throw new IllegalArgumentException("The process list contains an empty process.");
            }
            if (process.getPid() < 1 || process.getPid() > MAX_PID) {
                throw new IllegalArgumentException(
                        "PID must be between 1 and " + MAX_PID + ".");
            }
            if (!usedPids.add(process.getPid())) {
                throw new IllegalArgumentException(
                        "Duplicate PID found: P" + process.getPid() + ". Each PID must be unique.");
            }
            if (process.getArrivalTime() < 0 || process.getArrivalTime() > MAX_TIME_VALUE) {
                throw new IllegalArgumentException("P" + process.getPid()
                        + " arrival time must be between 0 and " + MAX_TIME_VALUE + ".");
            }
            if (process.getBurstTime() < 1 || process.getBurstTime() > MAX_TIME_VALUE) {
                throw new IllegalArgumentException("P" + process.getPid()
                        + " burst time must be between 1 and " + MAX_TIME_VALUE + ".");
            }
            if (checkPriority
                    && (process.getPriority() < 0 || process.getPriority() > MAX_PRIORITY)) {
                throw new IllegalArgumentException("P" + process.getPid()
                        + " priority must be between 0 and " + MAX_PRIORITY + ".");
            }
            process.resetMetrics();
        }
    }
}
