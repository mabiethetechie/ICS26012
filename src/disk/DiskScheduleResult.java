package disk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable result of one disk scheduling run. The GUI only reads from this
 * class; it never recomputes anything.
 *
 * Total head movement and average seek distance are calculated HERE, so every
 * algorithm that returns this class uses exactly the same formulas:
 *   Total   = sum of |to - from| over all steps
 *   Average = Total / number of requests
 *
 */
public final class DiskScheduleResult {

    /** One movement of the head from one cylinder to another. */
    public static final class Step {
        private final int from;
        private final int to;
        private final int distance;
        private final boolean requestServed; // false = boundary travel (no request there)

        public Step(int from, int to, boolean requestServed) {
            this.from = from;
            this.to = to;
            this.distance = Math.abs(to - from);
            this.requestServed = requestServed;
        }

        public int getFrom() { return from; }
        public int getTo() { return to; }
        public int getDistance() { return distance; }
        public boolean isRequestServed() { return requestServed; }
    }

    private final String algorithmName;
    private final int headStart;
    private final int diskSize;
    private final Direction direction;
    private final int requestCount;
    private final List<Step> steps;
    private final int totalHeadMovement;
    private final double averageSeekDistance;

    public DiskScheduleResult(String algorithmName, int headStart, int diskSize,
                              Direction direction, int requestCount, List<Step> steps) {
        this.algorithmName = algorithmName;
        this.headStart = headStart;
        this.diskSize = diskSize;
        this.direction = direction;
        this.requestCount = requestCount;
        this.steps = Collections.unmodifiableList(new ArrayList<Step>(steps));

        int total = 0;
        for (Step step : this.steps) {
            total += step.getDistance();
        }
        this.totalHeadMovement = total;

        // Divide by the number of REQUESTS, not the number of steps
        // (SCAN has an extra step for the trip to the disk end).
        this.averageSeekDistance = (requestCount == 0) ? 0.0 : (double) total / requestCount;
    }

    public String getAlgorithmName() { return algorithmName; }
    public int getHeadStart() { return headStart; }
    public int getDiskSize() { return diskSize; }
    public Direction getDirection() { return direction; }
    public int getRequestCount() { return requestCount; }
    public List<Step> getSteps() { return steps; }
    public int getTotalHeadMovement() { return totalHeadMovement; }
    public double getAverageSeekDistance() { return averageSeekDistance; }

    /**
     * Every cylinder the head visits, starting at the initial position.
     * Includes the disk-end cylinder for SCAN. Used for the path graph and
     * for the "53 -> 65 -> ... -> 199 -> 37" display.
     */
    public List<Integer> getPath() {
        List<Integer> path = new ArrayList<Integer>();
        path.add(headStart);
        for (Step step : steps) {
            path.add(step.getTo());
        }
        return path;
    }

    /** Only the cylinders that were real requests, in the order they were served. */
    public List<Integer> getServiceOrder() {
        List<Integer> order = new ArrayList<Integer>();
        for (Step step : steps) {
            if (step.isRequestServed()) {
                order.add(step.getTo());
            }
        }
        return order;
    }

    /** Calculation string for manual checking, e.g. "12 + 2 + 31 = 45". */
    public String getCalculation() {
        if (steps.isEmpty()) {
            return "0 = 0";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < steps.size(); i++) {
            if (i > 0) {
                sb.append(" + ");
            }
            sb.append(steps.get(i).getDistance());
        }
        sb.append(" = ").append(totalHeadMovement);
        return sb.toString();
    }
}
