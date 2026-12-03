package com.osproject.cpu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Shortest Remaining Time First (SRTF) - Preemptive CPU Scheduling Algorithm.
 * Owner: Andrei Isaiah Bryle Co
 */
public class SrtfScheduler implements CpuScheduler {

    private static final class ProcessState {
        final CpuProcess process;
        int remainingTime;
        int firstCpuTime = -1;
        int completionTime = -1;

        ProcessState(CpuProcess process) {
            this.process = process;
            this.remainingTime = process.getBurstTime();
        }
    }

    @Override
    public String getName() {
        return "Shortest Remaining Time First (SRTF)";
    }

    @Override
    public String getShortName() {
        return "SRTF";
    }

    @Override
    public String getOwner() {
        return "Andrei Isaiah Bryle Co";
    }

    @Override
    public String getDescription() {
        return "Preemptive version of SJF. Preempts only when a newly arriving process has a "
                + "remaining time strictly less than the currently running process.";
    }

    @Override
    public CpuSimulationResult schedule(List<CpuProcess> processes) {
        SjfScheduler.validateInput(processes);

        int n = processes.size();
        List<ProcessState> states = new ArrayList<ProcessState>(n);
        for (CpuProcess p : processes) {
            states.add(new ProcessState(p));
        }

        // Sort by arrival time, then burst/remaining, then PID
        Collections.sort(states, new Comparator<ProcessState>() {
            @Override
            public int compare(ProcessState a, ProcessState b) {
                if (a.process.getArrivalTime() != b.process.getArrivalTime()) {
                    return Integer.compare(a.process.getArrivalTime(), b.process.getArrivalTime());
                }
                if (a.process.getBurstTime() != b.process.getBurstTime()) {
                    return Integer.compare(a.process.getBurstTime(), b.process.getBurstTime());
                }
                return Integer.compare(a.process.getPid(), b.process.getPid());
            }
        });

        List<GanttSegment> segments = new ArrayList<GanttSegment>();
        int currentTime = 0;
        int completedCount = 0;
        int busyTime = 0;
        ProcessState running = null;

        while (completedCount < n) {
            // Find the best ready process
            ProcessState bestReady = null;
            for (ProcessState st : states) {
                if (st.remainingTime > 0 && st.process.getArrivalTime() <= currentTime) {
                    if (bestReady == null || isBetterSrtfCandidate(st, bestReady)) {
                        bestReady = st;
                    }
                }
            }

            if (bestReady == null) {
                // CPU is idle until the next uncompleted arrival
                int nextArrival = Integer.MAX_VALUE;
                for (ProcessState st : states) {
                    if (st.remainingTime > 0 && st.process.getArrivalTime() > currentTime) {
                        nextArrival = Math.min(nextArrival, st.process.getArrivalTime());
                    }
                }
                appendSegment(segments, GanttSegment.IDLE_PID, currentTime, nextArrival);
                currentTime = nextArrival;
                running = null;
                continue;
            }

            // Decide whether to keep running or switch
            if (running == null || running.remainingTime == 0) {
                running = bestReady;
            } else if (bestReady != running && bestReady.remainingTime < running.remainingTime) {
                // Preempt only if strictly less remaining time
                running = bestReady;
            }

            if (running.firstCpuTime == -1) {
                running.firstCpuTime = currentTime;
            }

            // Advance to next event: either running finishes or next arrival occurs
            int finishTime = currentTime + running.remainingTime;
            int nextArrival = Integer.MAX_VALUE;
            for (ProcessState st : states) {
                if (st.remainingTime > 0 && st.process.getArrivalTime() > currentTime) {
                    nextArrival = Math.min(nextArrival, st.process.getArrivalTime());
                }
            }

            int nextEventTime = Math.min(finishTime, nextArrival);
            int delta = nextEventTime - currentTime;

            appendSegment(segments, running.process.getPid(), currentTime, nextEventTime);
            running.remainingTime -= delta;
            busyTime += delta;
            currentTime = nextEventTime;

            if (running.remainingTime == 0) {
                running.completionTime = currentTime;
                completedCount++;
                running = null;
            }
        }

        List<ProcessResult> results = new ArrayList<ProcessResult>(n);
        for (ProcessState st : states) {
            int arrival = st.process.getArrivalTime();
            int burst = st.process.getBurstTime();
            int completion = st.completionTime;
            int turnaround = completion - arrival;
            int waiting = turnaround - burst;
            int response = st.firstCpuTime - arrival;

            results.add(new ProcessResult(
                    st.process.getPid(),
                    arrival,
                    burst,
                    completion,
                    turnaround,
                    waiting,
                    response));
        }

        return SjfScheduler.buildSimulationResult(segments, results, currentTime, busyTime, n);
    }

    private boolean isBetterSrtfCandidate(ProcessState candidate, ProcessState currentBest) {
        if (candidate.remainingTime != currentBest.remainingTime) {
            return candidate.remainingTime < currentBest.remainingTime;
        }
        if (candidate.process.getArrivalTime() != currentBest.process.getArrivalTime()) {
            return candidate.process.getArrivalTime() < currentBest.process.getArrivalTime();
        }
        return candidate.process.getPid() < currentBest.process.getPid();
    }

    private void appendSegment(List<GanttSegment> segments, int pid, int start, int end) {
        if (start >= end) {
            return;
        }
        if (!segments.isEmpty()) {
            GanttSegment last = segments.get(segments.size() - 1);
            if (last.getPid() == pid && last.getEndTime() == start) {
                segments.set(segments.size() - 1, new GanttSegment(pid, last.getStartTime(), end));
                return;
            }
        }
        segments.add(new GanttSegment(pid, start, end));
    }
}
