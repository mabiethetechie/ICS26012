# CPU and Disk Scheduling Simulator

ICS26012 – Operating Systems, Alternative Assessment (Final Period)
Section: 3ITD

| Member | Algorithm |
|---|---|
| Agcanas, James Matthew | Priority, Non-Preemptive (CPU) |
| Cancio, Mari Beatrice | LOOK (Disk) |
| Palomera, Ralph Angelo | SCAN (Disk) |
| Semana, Frincezz Aimber Joyce | FCFS – First-Come First-Served (CPU) |

Repository link: **[ADD YOUR GITHUB/GITLAB LINK HERE]** (required by section 4.7 of the project guidelines)

---

## Requirements

- **Java 8 or newer** (JRE to run, JDK to compile). The JAR is compiled for Java 8 bytecode, so it runs on any lab computer with Java 8, 11, 17, 21 or later.
- No database, no internet connection, no extra libraries. Only the Java standard library and Swing are used.

## Running the program

Double-click `SchedulingSimulator.jar`, or open a Command Prompt in this folder and run:

```
java -jar SchedulingSimulator.jar
```

## Compiling from source

On Windows, double-click **`build.bat`**. It compiles everything in `src` and creates `SchedulingSimulator.jar`.

The same steps by hand, from this folder:

```
mkdir build
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d build @sources.txt
echo Main-Class: gui.MainApp> manifest.txt
jar cfm SchedulingSimulator.jar manifest.txt -C build .
```

macOS / Linux:

```
mkdir -p build
javac -encoding UTF-8 -d build $(find src -name "*.java")
printf "Main-Class: gui.MainApp\n" > manifest.txt
jar cfm SchedulingSimulator.jar manifest.txt -C build .
```

In NetBeans or IntelliJ, add the `src` folder as the source root and run `gui.MainApp`.

## Running the tests

Double-click **`run-tests.bat`**. It runs `test/AlgorithmTests.java`, which checks every algorithm against answers solved by hand and prints PASS/FAIL for each check. `test/GuiSmokeTest.java` drives the real GUI (clicks buttons, types bad input) and is optional.

## How to use

1. The **Main Menu** lists the four algorithms under **CPU Scheduling** and **Disk Scheduling**, plus **About** and **Exit**.
2. **CPU modules (FCFS, Priority):** type the PID, arrival time, burst time (and priority) and click **Add Process** (or press Enter). Repeat for each process (up to 100), then click **Calculate**. **Remove Selected** deletes highlighted rows. Results show the per-process table, averages, CPU utilization, throughput and a time-scaled Gantt chart with idle time.
3. **Disk modules (SCAN, LOOK):** enter the disk size N (default 200, cylinders 0 to N−1), initial head position, initial direction, and the request queue separated by commas or spaces (up to 1000 requests). Click **Calculate**. Results show the seek sequence, the head movement for each step, the total head movement, the average seek distance and a graph of the head's path.
4. Every module has **Load Sample Data**, **Reset / Clear**, **< Back to Main Menu** and **Exit**.

## Project structure

```
src/
  cpu/    CPU algorithm logic (no GUI code)
          CpuScheduler (shared interface), CpuScheduleResult (metrics),
          Process, GanttSegment, CpuInputValidator,
          FCFSScheduler (Semana), PriorityScheduler (Agcanas)
  disk/   Disk algorithm logic (no GUI code)
          DiskScheduler (shared interface), DiskScheduleResult (totals),
          Direction, ScanScheduler (Palomera), LookScheduler (Cancio)
  gui/    Swing screens
          MainApp (entry point, main menu, About), GroupInfo (names),
          CpuSchedulingPanel + GanttChartPanel, DiskSchedulingPanel + HeadPathPanel, Ui
test/     AlgorithmTests (hand-solved checks), GuiSmokeTest
docs/screenshots/   screenshots of every screen (for the User Manual)
```

## Conventions followed (ICS26012 section 4.3)

- Time starts at 0. Idle CPU intervals appear in the Gantt chart. Context-switch time is 0.
- CPU ties: earlier arrival first, then lower PID.
- Priority: lower number = higher priority. No aging. Non-preemptive: a running process is never interrupted.
- Turnaround = Completion − Arrival; Waiting = Turnaround − Burst; Response = First CPU time − Arrival; Utilization = busy ÷ total × 100; Throughput = processes ÷ total time (total time is counted from 0).
- Disk cylinders run 0 to N−1 (default N = 200). Head movement is the sum of |difference| between successive positions, starting from the initial head position. Average seek distance = total ÷ number of requests.
- Duplicate requests are served one after the other with zero movement.
- SCAN goes to the physical end of the disk (0 or N−1) before reversing. That trip counts in the total and is shown in the path as "disk end". LOOK turns around at the last pending request.

See `CHANGES_AND_TESTS.md` for the list of modifications made to the original code, the tests performed, and known limitations.
