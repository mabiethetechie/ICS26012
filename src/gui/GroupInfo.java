package gui;

/**
 * Group details shown on the About screen and on each module screen.
 * This is the only file that needs editing if names change; every screen
 * reads from here.
 */
public final class GroupInfo {

    public static final String COURSE = "ICS26012 - Operating Systems";
    public static final String SECTION = "3ITD";

    // Owner of each algorithm (shown on the module screen).
    public static final String FCFS_OWNER = "Semana, Frincezz Aimber Joyce";
    public static final String PRIORITY_OWNER = "Agcanas, James Matthew";
    public static final String SCAN_OWNER = "Palomera, Ralph Angelo";
    public static final String LOOK_OWNER = "Cancio, Mari Beatrice";

    /** Rows for the About screen: { member name, assigned algorithm }. */
    public static final String[][] MEMBERS = {
            {PRIORITY_OWNER, "Priority, Non-Preemptive (CPU Scheduling)"},
            {LOOK_OWNER, "LOOK (Disk Scheduling)"},
            {SCAN_OWNER, "SCAN (Disk Scheduling)"},
            {FCFS_OWNER, "FCFS - First-Come First-Served (CPU Scheduling)"},
    };

    private GroupInfo() {
    }
}
