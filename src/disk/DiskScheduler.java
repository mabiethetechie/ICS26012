package disk;

/**
 * Shared interface for every disk scheduling module
 * (SCAN, LOOK, ...). The main application only needs to know this
 * interface, so each member's algorithm can be plugged in without rewriting.
 *
 * Algorithms that ignore direction (e.g. FCFS, SSTF) may simply ignore
 * the direction parameter.
 *
 */
public interface DiskScheduler {

    /** Name shown in menus and result screens, e.g. "SCAN". */
    String getName();

    /**
     * Runs the algorithm.
     *
     * @param requests  cylinder numbers in the queue (arrival order)
     * @param headStart initial head position
     * @param diskSize  number of cylinders N (valid cylinders are 0 .. N-1)
     * @param direction initial head direction
     * @return the complete result (steps, total, average)
     * @throws IllegalArgumentException if any input is invalid
     */
    DiskScheduleResult schedule(int[] requests, int headStart, int diskSize, Direction direction);
}
