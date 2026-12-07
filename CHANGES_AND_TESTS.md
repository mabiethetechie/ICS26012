# Integration Notes: Modifications, Tests, Limitations

## 1. Summary of modifications to the original source code

The original folders (`FCFS`, `PRIO`, `SCAN`, `LOOK`) were left untouched. The integrated program is a new copy in `SchedulingSimulator/`.

### Shared pieces (new)
| File | Why |
|---|---|
| `cpu/CpuScheduler.java` | Shared CPU interface (section 4.4), matching the existing `DiskScheduler` interface. The GUI talks only to this interface. |
| `cpu/CpuScheduleResult.java` | Averages, CPU utilization and throughput were copied in both FCFS and Priority. They now live here once, with the same formulas (like `DiskScheduleResult` for disk). |
| `cpu/CpuInputValidator.java` | Priority's `validateProcesses()` moved here so FCFS gets the same protection (FCFS previously validated only in its console menu). |
| `cpu/GanttSegment.java` | FCFS and Priority each had an identical nested `Segment` class. Now one shared class. |
| `gui/*` | One GUI for the whole application (see below). |

### FCFS (Semana, Frincezz Aimber Joyce)
- Owner name added to the header (was `<Your Name>`).
- Uses the shared `Process` class (getters instead of direct fields) and `GanttSegment`.
- `run()` became `schedule()`, which returns a `CpuScheduleResult`; the average/utilization/throughput methods moved there.
- Turnaround/waiting/response now come from `Process.setSchedulingResults()`, using the same formulas as before.
- **Bug fixed:** averages divided by zero (NaN) for an empty list; empty input is now rejected with a message.
- **Unchanged:** sorting by arrival then PID, idle-gap handling, run-to-completion logic.
- The console tester `Main.java` is not part of the GUI program. It stays in the original `FCFS` folder. Its sample data is used for Load Sample Data.

### Priority, Non-Preemptive (Agcanas, James Matthew)
- `Process` became the shared process class for all CPU modules (no logic change).
- Same `schedule()` / `CpuScheduleResult` change as FCFS; limits moved to `CpuInputValidator`.
- **Unchanged:** the ready-queue comparator (priority, then arrival, then PID), idle handling, segment merging and non-preemption.
- `PriorityFrame`'s screen was generalized into `gui/CpuSchedulingPanel`, which both CPU modules use. Its Gantt chart moved to `gui/GanttChartPanel` with two additions: every block boundary time is labelled, and the chart stretches to fill the window. Its sample data is used for Load Sample Data.

### SCAN (Palomera, Ralph Angelo) and LOOK (Cancio, Mari Beatrice)
- Owner names added to the headers (were missing).
- `Direction`, `DiskScheduler` and `DiskScheduleResult` were identical in both folders. They are kept once in `disk/`.
- **No logic changes.** Both algorithms already matched section 4.3.
- `LookMain.java` (console tester) is not part of the GUI program. It stays in the original `LOOK` folder.
- New GUI: `gui/DiskSchedulingPanel` plus `gui/HeadPathPanel` (head-path graph).

### Process / design notes
- The GUI follows the reference images: the Main Menu is a stacked button list, the CPU screen has an Add Process row, Process Queue, Scheduling Results with averages and a Gantt chart, and the disk screen has Input on the left and Visualization and Result on the right.
- One window, with screens switched in place (no separate programs). Exit asks for confirmation, as in the reference.

## 2. Tests performed

### Automated: `test/AlgorithmTests.java` (74 checks, all passing)
Expected values were solved by hand.

| Area | Case | Expected (hand-solved) | Result |
|---|---|---|---|
| FCFS | Owner's sample (idle 9–15) | Gantt P1 0-5, P2 5-8, P3 8-9, Idle 9-15, P4 15-19; avg WT 1.75, avg TAT 5.00, avg RT 1.75, util 68.42%, throughput 0.2105 | PASS |
| FCFS | Reference screenshot data | avg CT 16.00, avg TAT 14.00, avg WT 9.20 (matches the screenshot) | PASS |
| FCFS | 3 processes arriving at 0, entered in reverse | P1, P2, P3 (lower PID first) | PASS |
| FCFS | First arrival at t=3 | Idle 0-3 shown; util 40%, throughput 0.2 | PASS |
| Priority | Owner's 10-process sample | 4 idle intervals; avg WT 1.50, avg TAT 4.10, util 74.29%, throughput 0.2857 | PASS |
| Priority | Higher-priority process arrives mid-burst | No preemption: P1 0-5, P2 5-7, P3 7-8 | PASS |
| Priority | Equal priority, different arrival / same arrival | Earlier arrival, then lower PID | PASS |
| Priority | Classic textbook set (all at 0) | P2 P5 P1 P3 P4, avg WT 8.2 | PASS |
| CPU | Empty list, negative arrival, burst 0, duplicate PID, PID 0, negative priority | Clear error message, no crash | PASS |
| CPU | Same input scheduled twice | Identical result | PASS |
| SCAN | N=200, head 53, Up, queue 98 183 37 122 14 124 65 67 | 53→…→183→199→37→14, total 331, avg 41.38 | PASS |
| SCAN | Same, Down | 53→37→14→0→65…183, total 236, avg 29.50 | PASS |
| LOOK | Same, Up | total 299, avg 37.38 | PASS |
| LOOK | Same, Down | total 208, avg 26.00 | PASS |
| SCAN/LOOK | Duplicates + request at head position | Zero-movement steps; average divides by all 5 requests | PASS |
| SCAN | Head at 199 moving Up / head at 0 moving Down | No extra boundary step | PASS |
| LOOK | Requests at 0 and 199 | 100→199→0, total 298 | PASS |
| SCAN | Custom N=50 | Turns at 49 | PASS |
| SCAN/LOOK | No requests in the initial direction | SCAN still goes to the end; LOOK reverses at once | PASS |
| SCAN/LOOK | 25 requests | All served; totals match the formula | PASS |
| Disk | Empty queue, request = N, negative request, head out of range, no direction, size 0 | Clear error message | PASS |

### GUI: `test/GuiSmokeTest.java` (run under a virtual display, all passing)
- All four modules open from the Main Menu; Back to Main Menu returns to the menu; About opens.
- Load Sample Data → Calculate shows the same numbers as the hand-solved answers above.
- 12 processes typed one by one (with simultaneous arrivals) in FCFS; 22 disk requests in LOOK (Down): total 295, avg 13.41, checked by hand.
- Invalid input shows an "Input Error" dialog and the program keeps running: empty PID, negative arrival, non-numeric arrival, burst 0, duplicate PID, empty queue, empty, negative or non-numeric priority, non-numeric request, request out of range, negative request, empty head, head = N, negative disk size, empty request queue.
- No uncaught exceptions during the whole run.
- Build: compiled with `--release 8`. The JAR was also started on Java 11 and 21.

## 3. Remaining issues and limitations
1. **Sample data**: the PDF says Load Sample Data should use the facilitator's practice problem sets. Those were not in the project folder, so the buttons load each owner's own sample (and the classic textbook disk set). To change them, edit the arrays at the top of `gui/MainApp.java`.
2. **Repository link**: add it to `README.md` (required by section 4.7).
3. **SCAN interpretation**: SCAN always travels to the physical end in the initial direction, even when no requests are left on the other side. This follows section 4.3 ("SCAN … travel to the physical end of the disk") and the usual textbook version. If the facilitator's answer key differs, the place to change is the "Go all the way to the physical end" block in `ScanScheduler.java`.
4. PIDs are positive whole numbers (shown as P1, P2, …). Typing "P3" is also accepted.
5. Limits: CPU up to 100 processes, times up to 1,000,000. Disk size up to 100,000 cylinders, up to 1000 requests.
