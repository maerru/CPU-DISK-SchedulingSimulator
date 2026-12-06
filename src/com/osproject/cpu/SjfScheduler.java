package com.osproject.cpu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Shortest Job First (SJF) - Non-Preemptive CPU Scheduling Algorithm.
 * Owner: Andrei Isaiah Bryle Co
 */
public class SjfScheduler implements CpuScheduler {

    @Override
    public String getName() {
        return "Shortest Job First (SJF)";
    }

    @Override
    public String getShortName() {
        return "SJF";
    }

    @Override
    public String getOwner() {
        return "Andrei Isaiah Bryle Co";
    }

    @Override
    public String getDescription() {
        return "Non-preemptive scheduling that selects the ready process with the smallest burst time. "
                + "Ties are broken by earlier arrival time, then lower PID.";
    }

    @Override
    public CpuSimulationResult schedule(List<CpuProcess> processes) {
        validateInput(processes);

        int n = processes.size();
        List<CpuProcess> remaining = new ArrayList<CpuProcess>(processes);
        // Sort initially by arrival, then burst, then PID for deterministic next-arrival lookup
        Collections.sort(remaining, new Comparator<CpuProcess>() {
            @Override
            public int compare(CpuProcess a, CpuProcess b) {
                if (a.getArrivalTime() != b.getArrivalTime()) {
                    return Integer.compare(a.getArrivalTime(), b.getArrivalTime());
                }
                if (a.getBurstTime() != b.getBurstTime()) {
                    return Integer.compare(a.getBurstTime(), b.getBurstTime());
                }
                return Integer.compare(a.getPid(), b.getPid());
            }
        });

        List<GanttSegment> segments = new ArrayList<GanttSegment>();
        List<ProcessResult> results = new ArrayList<ProcessResult>();
        int currentTime = 0;
        int busyTime = 0;

        while (!remaining.isEmpty()) {
            CpuProcess best = null;
            for (CpuProcess p : remaining) {
                if (p.getArrivalTime() <= currentTime) {
                    if (best == null || isBetterSjfCandidate(p, best)) {
                        best = p;
                    }
                }
            }

            if (best == null) {
                int nextArrival = remaining.get(0).getArrivalTime();
                segments.add(new GanttSegment(GanttSegment.IDLE_PID, currentTime, nextArrival));
                currentTime = nextArrival;
                continue;
            }

            remaining.remove(best);
            int startTime = currentTime;
            int completionTime = startTime + best.getBurstTime();
            int turnaroundTime = completionTime - best.getArrivalTime();
            int waitingTime = turnaroundTime - best.getBurstTime();
            int responseTime = startTime - best.getArrivalTime();

            segments.add(new GanttSegment(best.getPid(), startTime, completionTime));
            results.add(new ProcessResult(
                    best.getPid(),
                    best.getArrivalTime(),
                    best.getBurstTime(),
                    completionTime,
                    turnaroundTime,
                    waitingTime,
                    responseTime));

            busyTime += best.getBurstTime();
            currentTime = completionTime;
        }

        return buildSimulationResult(segments, results, currentTime, busyTime, n);
    }

    private boolean isBetterSjfCandidate(CpuProcess candidate, CpuProcess currentBest) {
        if (candidate.getBurstTime() != currentBest.getBurstTime()) {
            return candidate.getBurstTime() < currentBest.getBurstTime();
        }
        if (candidate.getArrivalTime() != currentBest.getArrivalTime()) {
            return candidate.getArrivalTime() < currentBest.getArrivalTime();
        }
        return candidate.getPid() < currentBest.getPid();
    }

    static void validateInput(List<CpuProcess> processes) {
        if (processes == null || processes.isEmpty()) {
            throw new IllegalArgumentException("At least one process is required.");
        }
        Set<Integer> seenPids = new HashSet<Integer>();
        for (CpuProcess p : processes) {
            if (p == null) {
                throw new IllegalArgumentException("Process list cannot contain null entries.");
            }
            if (!seenPids.add(p.getPid())) {
                throw new IllegalArgumentException("Duplicate PID found: " + p.getPid());
            }
        }
    }

    static CpuSimulationResult buildSimulationResult(
            List<GanttSegment> segments,
            List<ProcessResult> results,
            int totalTime,
            int busyTime,
            int processCount) {
        Collections.sort(results, new Comparator<ProcessResult>() {
            @Override
            public int compare(ProcessResult a, ProcessResult b) {
                return Integer.compare(a.getPid(), b.getPid());
            }
        });

        double sumWaiting = 0.0;
        double sumTurnaround = 0.0;
        double sumResponse = 0.0;
        for (ProcessResult r : results) {
            sumWaiting += r.getWaitingTime();
            sumTurnaround += r.getTurnaroundTime();
            sumResponse += r.getResponseTime();
        }

        double avgWaiting = sumWaiting / processCount;
        double avgTurnaround = sumTurnaround / processCount;
        double avgResponse = sumResponse / processCount;
        double utilization = totalTime > 0 ? (busyTime / (double) totalTime) * 100.0 : 0.0;
        double throughput = totalTime > 0 ? processCount / (double) totalTime : 0.0;

        return new CpuSimulationResult(
                segments,
                results,
                avgWaiting,
                avgTurnaround,
                avgResponse,
                utilization,
                throughput,
                totalTime,
                busyTime);
    }
}
