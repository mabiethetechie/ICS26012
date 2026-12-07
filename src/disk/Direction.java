package disk;

/**
 * Direction in which the disk head is initially moving.
 *
 * UP   = toward higher-numbered cylinders (toward cylinder N-1).
 * DOWN = toward lower-numbered cylinders (toward cylinder 0).
 *
 */
public enum Direction {
    UP,
    DOWN
}
