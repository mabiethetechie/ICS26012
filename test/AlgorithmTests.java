import cpu.CpuScheduleResult;
import cpu.CpuScheduler;
import cpu.FCFSScheduler;
import cpu.GanttSegment;
import cpu.PriorityScheduler;
import cpu.Process;
import disk.Direction;
import disk.DiskScheduleResult;
import disk.DiskScheduler;
import disk.LookScheduler;
import disk.ScanScheduler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Stand-alone tests for the four algorithms (no GUI, no extra libraries).
 * Every expected value below was solved by hand using the ICS26012 4.3
 * conventions. Run:  java -cp build;test-build AlgorithmTests
 */
public class AlgorithmTests {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        fcfsSampleWithIdleGap();
        fcfsReferenceScreenshotData();
        fcfsTiesOnArrivalGoToLowerPid();
        fcfsIdleAtTimeZero();
        priorityTenProcessSample();
        priorityIsNonPreemptive();
        priorityTieBreaking();
        priorityAllArriveAtZero();
        cpuValidation();
        cpuRerunGivesSameResult();

        scanClassicUp();
        scanClassicDown();
        lookClassicUp();
        lookClassicDown();
        duplicatesAndRequestAtHead();
        boundaryHeadPositions();
        noRequestsInInitialDirection();
        twentyRequests();
        diskValidation();

        System.out.println();
        System.out.println("PASSED: " + passed + "   FAILED: " + failed);
        if (failed > 0) System.exit(1);
    }

    // ------------------------------------------------------------- CPU tests

    /** FCFS console sample (owner's data): idle from 9 to 15. */
    static void fcfsSampleWithIdleGap() {
        CpuScheduleResult r = new FCFSScheduler().schedule(list(
                p(1, 0, 5), p(2, 2, 3), p(3, 4, 1), p(4, 15, 4)));
        check("FCFS sample gantt", gantt(r), "P1[0-5] P2[5-8] P3[8-9] Idle[9-15] P4[15-19]");
        checkTimes("FCFS sample CT", r, "completion", 5, 8, 9, 19);
        checkTimes("FCFS sample TAT", r, "turnaround", 5, 6, 5, 4);
        checkTimes("FCFS sample WT", r, "waiting", 0, 3, 4, 0);
        checkTimes("FCFS sample RT", r, "response", 0, 3, 4, 0);
        checkNum("FCFS sample avg WT", r.averageWaitingTime(), 1.75);
        checkNum("FCFS sample avg TAT", r.averageTurnaroundTime(), 5.0);
        checkNum("FCFS sample avg RT", r.averageResponseTime(), 1.75);
        checkNum("FCFS sample util", r.cpuUtilization(), 13.0 / 19 * 100);
        checkNum("FCFS sample throughput", r.throughput(), 4.0 / 19);
    }

    /** Data in the FCFS reference screenshot: avg TAT 14.00, avg WT 9.20. */
    static void fcfsReferenceScreenshotData() {
        CpuScheduleResult r = new FCFSScheduler().schedule(list(
                p(1, 0, 4), p(2, 2, 6), p(3, 4, 2), p(4, 3, 4), p(5, 1, 8)));
        check("FCFS screenshot gantt", gantt(r), "P1[0-4] P5[4-12] P2[12-18] P4[18-22] P3[22-24]");
        checkNum("FCFS screenshot avg TAT", r.averageTurnaroundTime(), 14.0);
        checkNum("FCFS screenshot avg WT", r.averageWaitingTime(), 9.2);
        checkNum("FCFS screenshot avg CT", r.averageCompletionTime(), 16.0);
        checkNum("FCFS screenshot util", r.cpuUtilization(), 100.0);
    }

    static void fcfsTiesOnArrivalGoToLowerPid() {
        // Entered in reverse order on purpose.
        CpuScheduleResult r = new FCFSScheduler().schedule(list(
                p(3, 0, 2), p(2, 0, 2), p(1, 0, 2)));
        check("FCFS tie -> lower PID", gantt(r), "P1[0-2] P2[2-4] P3[4-6]");
    }

    static void fcfsIdleAtTimeZero() {
        CpuScheduleResult r = new FCFSScheduler().schedule(list(p(1, 3, 2)));
        check("FCFS idle at t=0", gantt(r), "Idle[0-3] P1[3-5]");
        checkNum("FCFS idle util", r.cpuUtilization(), 40.0);
        checkNum("FCFS idle throughput", r.throughput(), 0.2);
    }

    /** James's 10-process sample, solved by hand. */
    static void priorityTenProcessSample() {
        CpuScheduleResult r = new PriorityScheduler().schedule(list(
                p(1, 2, 4, 2), p(2, 3, 3, 1), p(3, 4, 2, 1), p(4, 12, 3, 0), p(5, 12, 2, 2),
                p(6, 20, 2, 1), p(7, 20, 4, 3), p(8, 26, 2, 0), p(9, 26, 1, 0), p(10, 32, 3, 2)));
        check("PRIO sample gantt", gantt(r),
                "Idle[0-2] P1[2-6] P2[6-9] P3[9-11] Idle[11-12] P4[12-15] P5[15-17] "
                        + "Idle[17-20] P6[20-22] P7[22-26] P8[26-28] P9[28-29] Idle[29-32] P10[32-35]");
        checkTimes("PRIO sample CT", r, "completion", 6, 9, 11, 15, 17, 22, 26, 28, 29, 35);
        checkTimes("PRIO sample WT", r, "waiting", 0, 3, 5, 0, 3, 0, 2, 0, 2, 0);
        checkNum("PRIO sample avg TAT", r.averageTurnaroundTime(), 4.1);
        checkNum("PRIO sample avg WT", r.averageWaitingTime(), 1.5);
        checkNum("PRIO sample avg RT", r.averageResponseTime(), 1.5);
        checkNum("PRIO sample util", r.cpuUtilization(), 26.0 / 35 * 100);
        checkNum("PRIO sample throughput", r.throughput(), 10.0 / 35);
    }

    /** P2 (priority 0) arrives while P1 runs: P1 must NOT be preempted. */
    static void priorityIsNonPreemptive() {
        CpuScheduleResult r = new PriorityScheduler().schedule(list(
                p(1, 0, 5, 5), p(2, 1, 2, 0), p(3, 2, 1, 3)));
        check("PRIO non-preemptive", gantt(r), "P1[0-5] P2[5-7] P3[7-8]");
    }

    /** Same priority: earlier arrival first, then lower PID. */
    static void priorityTieBreaking() {
        CpuScheduleResult r = new PriorityScheduler().schedule(list(
                p(1, 0, 3, 1), p(4, 1, 1, 2), p(3, 2, 1, 2), p(2, 1, 1, 2)));
        // t=3: P4(arr1,pr2) P2(arr1,pr2) P3(arr2,pr2) -> P2 (arr 1, lower PID), P4, P3
        check("PRIO tie-break", gantt(r), "P1[0-3] P2[3-4] P4[4-5] P3[5-6]");
    }

    static void priorityAllArriveAtZero() {
        CpuScheduleResult r = new PriorityScheduler().schedule(list(
                p(1, 0, 10, 3), p(2, 0, 1, 1), p(3, 0, 2, 4), p(4, 0, 1, 5), p(5, 0, 5, 2)));
        // Classic textbook set: P2 P5 P1 P3 P4, avg WT = (6+0+16+18+1)/5 = 8.2
        check("PRIO classic gantt", gantt(r), "P2[0-1] P5[1-6] P1[6-16] P3[16-18] P4[18-19]");
        checkNum("PRIO classic avg WT", r.averageWaitingTime(), 8.2);
    }

    static void cpuValidation() {
        CpuScheduler f = new FCFSScheduler();
        CpuScheduler pr = new PriorityScheduler();
        expectError("CPU empty list", () -> f.schedule(new ArrayList<Process>()));
        expectError("CPU negative arrival", () -> f.schedule(list(p(1, -1, 3))));
        expectError("CPU zero burst", () -> f.schedule(list(p(1, 0, 0))));
        expectError("CPU duplicate PID", () -> f.schedule(list(p(1, 0, 2), p(1, 1, 2))));
        expectError("CPU PID 0", () -> f.schedule(list(p(0, 0, 2))));
        expectError("PRIO negative priority", () -> pr.schedule(list(p(1, 0, 2, -1))));
    }

    static void cpuRerunGivesSameResult() {
        List<Process> in = list(p(1, 0, 3, 2), p(2, 1, 2, 1));
        PriorityScheduler s = new PriorityScheduler();
        String first = gantt(s.schedule(in));
        String second = gantt(s.schedule(in));
        check("PRIO re-run identical", second, first);
    }

    // ------------------------------------------------------------ Disk tests

    static final int[] CLASSIC = {98, 183, 37, 122, 14, 124, 65, 67};

    static void scanClassicUp() {
        DiskScheduleResult r = new ScanScheduler().schedule(CLASSIC, 53, 200, Direction.UP);
        check("SCAN up path", r.getPath().toString(), "[53, 65, 67, 98, 122, 124, 183, 199, 37, 14]");
        check("SCAN up order", r.getServiceOrder().toString(), "[65, 67, 98, 122, 124, 183, 37, 14]");
        checkNum("SCAN up total", r.getTotalHeadMovement(), 331);
        checkNum("SCAN up avg", r.getAverageSeekDistance(), 331.0 / 8);
    }

    static void scanClassicDown() {
        DiskScheduleResult r = new ScanScheduler().schedule(CLASSIC, 53, 200, Direction.DOWN);
        check("SCAN down path", r.getPath().toString(), "[53, 37, 14, 0, 65, 67, 98, 122, 124, 183]");
        checkNum("SCAN down total", r.getTotalHeadMovement(), 236);
        checkNum("SCAN down avg", r.getAverageSeekDistance(), 29.5);
    }

    static void lookClassicUp() {
        DiskScheduleResult r = new LookScheduler().schedule(CLASSIC, 53, 200, Direction.UP);
        check("LOOK up path", r.getPath().toString(), "[53, 65, 67, 98, 122, 124, 183, 37, 14]");
        checkNum("LOOK up total", r.getTotalHeadMovement(), 299);
        checkNum("LOOK up avg", r.getAverageSeekDistance(), 299.0 / 8);
    }

    static void lookClassicDown() {
        DiskScheduleResult r = new LookScheduler().schedule(CLASSIC, 53, 200, Direction.DOWN);
        check("LOOK down path", r.getPath().toString(), "[53, 37, 14, 65, 67, 98, 122, 124, 183]");
        checkNum("LOOK down total", r.getTotalHeadMovement(), 208);
        checkNum("LOOK down avg", r.getAverageSeekDistance(), 26.0);
    }

    static void duplicatesAndRequestAtHead() {
        int[] q = {50, 10, 50, 90, 10};
        DiskScheduleResult s = new ScanScheduler().schedule(q, 50, 200, Direction.UP);
        check("SCAN dup path", s.getPath().toString(), "[50, 50, 50, 90, 199, 10, 10]");
        checkNum("SCAN dup total", s.getTotalHeadMovement(), 40 + 109 + 189);
        checkNum("SCAN dup avg (/5 requests)", s.getAverageSeekDistance(), 338.0 / 5);
        DiskScheduleResult l = new LookScheduler().schedule(q, 50, 200, Direction.DOWN);
        check("LOOK dup path", l.getPath().toString(), "[50, 50, 50, 10, 10, 90]");
        checkNum("LOOK dup total", l.getTotalHeadMovement(), 40 + 80);
    }

    static void boundaryHeadPositions() {
        // Head already at the top end, moving up: no extra boundary step.
        DiskScheduleResult a = new ScanScheduler().schedule(new int[]{199, 100}, 199, 200, Direction.UP);
        check("SCAN head at N-1", a.getPath().toString(), "[199, 199, 100]");
        checkNum("SCAN head at N-1 total", a.getTotalHeadMovement(), 99);
        // Head at 0 moving down.
        DiskScheduleResult b = new ScanScheduler().schedule(new int[]{0, 5}, 0, 200, Direction.DOWN);
        check("SCAN head at 0", b.getPath().toString(), "[0, 0, 5]");
        // Requests at both physical ends.
        DiskScheduleResult c = new LookScheduler().schedule(new int[]{0, 199}, 100, 200, Direction.UP);
        check("LOOK ends", c.getPath().toString(), "[100, 199, 0]");
        checkNum("LOOK ends total", c.getTotalHeadMovement(), 99 + 199);
        // Custom disk size N = 50 (cylinders 0..49).
        DiskScheduleResult d = new ScanScheduler().schedule(new int[]{10, 40}, 20, 50, Direction.UP);
        check("SCAN N=50", d.getPath().toString(), "[20, 40, 49, 10]");
    }

    static void noRequestsInInitialDirection() {
        // All requests below the head while moving UP.
        DiskScheduleResult s = new ScanScheduler().schedule(new int[]{30, 10}, 100, 200, Direction.UP);
        check("SCAN none ahead", s.getPath().toString(), "[100, 199, 30, 10]");
        DiskScheduleResult l = new LookScheduler().schedule(new int[]{30, 10}, 100, 200, Direction.UP);
        check("LOOK none ahead (reverses at once)", l.getPath().toString(), "[100, 30, 10]");
    }

    static void twentyRequests() {
        int[] q = new int[25];
        for (int i = 0; i < q.length; i++) q[i] = (i * 37 + 11) % 200;
        DiskScheduleResult s = new ScanScheduler().schedule(q, 100, 200, Direction.UP);
        DiskScheduleResult l = new LookScheduler().schedule(q, 100, 200, Direction.UP);
        checkNum("SCAN 25 requests served", s.getServiceOrder().size(), 25);
        checkNum("LOOK 25 requests served", l.getServiceOrder().size(), 25);
        // Independent formula check: up then down.
        int max = 0, min = 199;
        for (int c : q) { max = Math.max(max, c); min = Math.min(min, c); }
        checkNum("SCAN 25 total", s.getTotalHeadMovement(), (199 - 100) + (199 - min));
        checkNum("LOOK 25 total", l.getTotalHeadMovement(), (max - 100) + (max - min));
    }

    static void diskValidation() {
        DiskScheduler s = new ScanScheduler();
        expectError("DISK empty", () -> s.schedule(new int[0], 50, 200, Direction.UP));
        expectError("DISK request = N", () -> s.schedule(new int[]{200}, 50, 200, Direction.UP));
        expectError("DISK negative request", () -> s.schedule(new int[]{-1}, 50, 200, Direction.UP));
        expectError("DISK head out of range", () -> s.schedule(new int[]{5}, 200, 200, Direction.UP));
        expectError("DISK no direction", () -> new LookScheduler().schedule(new int[]{5}, 50, 200, null));
        expectError("DISK size 0", () -> s.schedule(new int[]{0}, 0, 0, Direction.UP));
    }

    // --------------------------------------------------------------- helpers

    static Process p(int pid, int at, int bt) { return new Process(pid, at, bt); }
    static Process p(int pid, int at, int bt, int pr) { return new Process(pid, at, bt, pr); }
    static List<Process> list(Process... ps) { return new ArrayList<Process>(Arrays.asList(ps)); }

    static String gantt(CpuScheduleResult r) {
        StringBuilder sb = new StringBuilder();
        for (GanttSegment g : r.getGantt()) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(g.getLabel()).append('[').append(g.getStart()).append('-').append(g.getEnd()).append(']');
        }
        return sb.toString();
    }

    /** Checks one column of the per-process table (results are sorted by PID). */
    static void checkTimes(String name, CpuScheduleResult r, String what, int... expected) {
        int[] actual = new int[r.getProcesses().size()];
        for (int i = 0; i < actual.length; i++) {
            Process p = r.getProcesses().get(i);
            if (what.equals("completion")) actual[i] = p.getCompletionTime();
            else if (what.equals("turnaround")) actual[i] = p.getTurnaroundTime();
            else if (what.equals("waiting")) actual[i] = p.getWaitingTime();
            else actual[i] = p.getResponseTime();
        }
        check(name, Arrays.toString(actual), Arrays.toString(expected));
    }

    static void check(String name, String actual, String expected) {
        if (actual.equals(expected)) { passed++; System.out.println("PASS  " + name); }
        else { failed++; System.out.println("FAIL  " + name + "\n      expected: " + expected + "\n      actual:   " + actual); }
    }

    static void checkNum(String name, double actual, double expected) {
        check(name, String.format("%.6f", actual), String.format("%.6f", expected));
    }

    static void expectError(String name, Runnable action) {
        try {
            action.run();
            failed++;
            System.out.println("FAIL  " + name + " (no error was raised)");
        } catch (IllegalArgumentException e) {
            passed++;
            System.out.println("PASS  " + name + "  -> \"" + e.getMessage() + "\"");
        } catch (RuntimeException e) {
            failed++;
            System.out.println("FAIL  " + name + " (wrong exception " + e + ")");
        }
    }
}
