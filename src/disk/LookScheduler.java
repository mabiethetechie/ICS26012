package disk;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Owner: Cancio, Mari Beatrice
 *
 * LOOK disk scheduling.
 *
 * Course convention (same as the SCAN module):
 *  - Cylinders run from 0 to N-1 (default N = 200).
 *  - The head first moves in the initial direction, serving requests on the way.
 *  - It stops at the LAST REQUEST in that direction. It does NOT go to the
 *    physical end of the disk (this is the only difference from SCAN).
 *  - At the last request it reverses and serves the remaining requests,
 *    then stops at the last request.
 *  - Total head movement = sum of |difference| between successive head positions,
 *    starting from the initial head position.
 *  - Duplicate requests are served consecutively with zero extra movement.
 *
 */
public class LookScheduler implements DiskScheduler {

    public static final int DEFAULT_DISK_SIZE = 200;

    @Override
    public String getName() {
        return "LOOK";
    }

    @Override
    public DiskScheduleResult schedule(int[] requests, int headStart, int diskSize, Direction direction) {
        validateInput(requests, headStart, diskSize, direction);

        // 1. Sort a COPY of the queue so the caller's array is never changed.
        int[] sorted = requests.clone();
        Arrays.sort(sorted);

        // 2. Split the requests into the part the head meets first (firstSweep)
        //    and the part served after reversing (secondSweep).
        List<Integer> firstSweep = new ArrayList<Integer>();
        List<Integer> secondSweep = new ArrayList<Integer>();

        if (direction == Direction.UP) {
            for (int request : sorted) {
                if (request >= headStart) {      // at the head, or above it
                    firstSweep.add(request);     // already ascending
                } else {
                    secondSweep.add(request);
                }
            }
            Collections.reverse(secondSweep);    // coming back down: highest first
        } else {
            for (int request : sorted) {
                if (request <= headStart) {      // at the head, or below it
                    firstSweep.add(request);
                } else {
                    secondSweep.add(request);    // already ascending
                }
            }
            Collections.reverse(firstSweep);     // going down: highest first
        }

        // 3. Move the head and record every step.
        List<DiskScheduleResult.Step> steps = new ArrayList<DiskScheduleResult.Step>();
        int current = headStart;

        current = serveInOrder(firstSweep, current, steps);

        // LOOK: no trip to the disk end. The head reverses right here, at the
        // last request of the first sweep, and serves whatever is left.
        serveInOrder(secondSweep, current, steps);

        return new DiskScheduleResult(getName(), headStart, diskSize, direction, requests.length, steps);
    }

    /** Moves the head to each request in the given order; returns the final head position. */
    private int serveInOrder(List<Integer> orderedRequests, int current, List<DiskScheduleResult.Step> steps) {
        for (int request : orderedRequests) {
            steps.add(new DiskScheduleResult.Step(current, request, true));
            current = request;
        }
        return current;
    }

    /** Rejects bad input with a clear message the GUI can show directly. */
    private void validateInput(int[] requests, int headStart, int diskSize, Direction direction) {
        if (requests == null || requests.length == 0) {
            throw new IllegalArgumentException("The request queue is empty. Enter at least one cylinder number.");
        }
        if (diskSize < 1) {
            throw new IllegalArgumentException("Disk size must be at least 1 cylinder.");
        }
        if (direction == null) {
            throw new IllegalArgumentException("Please choose the initial direction.");
        }
        if (headStart < 0 || headStart > diskSize - 1) {
            throw new IllegalArgumentException("Head position " + headStart
                    + " is out of range. It must be between 0 and " + (diskSize - 1) + ".");
        }
        for (int request : requests) {
            if (request < 0 || request > diskSize - 1) {
                throw new IllegalArgumentException("Request " + request
                        + " is out of range. Cylinders must be between 0 and " + (diskSize - 1) + ".");
            }
        }
    }
}
