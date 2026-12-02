package com.osproject.cpu;

import java.util.Collections;
import java.util.List;

/**
 * Aggregated output of a CPU scheduling simulation.
 */
public final class CpuSimulationResult {
    private final List<GanttSegment> ganttSegments;
    private final List<ProcessResult> processResults;
    private final double avgWaitingTime;
    private final double avgTurnaroundTime;
    private final double avgResponseTime;
    private final double cpuUtilization;
    private final double throughput;
    private final int totalTime;
    private final int busyTime;

    public CpuSimulationResult(
            List<GanttSegment> ganttSegments,
            List<ProcessResult> processResults,
            double avgWaitingTime,
            double avgTurnaroundTime,
            double avgResponseTime,
            double cpuUtilization,
            double throughput,
            int totalTime,
            int busyTime) {
        this.ganttSegments = Collections.unmodifiableList(ganttSegments);
        this.processResults = Collections.unmodifiableList(processResults);
        this.avgWaitingTime = avgWaitingTime;
        this.avgTurnaroundTime = avgTurnaroundTime;
        this.avgResponseTime = avgResponseTime;
        this.cpuUtilization = cpuUtilization;
        this.throughput = throughput;
        this.totalTime = totalTime;
        this.busyTime = busyTime;
    }

    public List<GanttSegment> getGanttSegments() {
        return ganttSegments;
    }

    public List<ProcessResult> getProcessResults() {
        return processResults;
    }

    public double getAvgWaitingTime() {
        return avgWaitingTime;
    }

    public double getAvgTurnaroundTime() {
        return avgTurnaroundTime;
    }

    public double getAvgResponseTime() {
        return avgResponseTime;
    }

    public double getCpuUtilization() {
        return cpuUtilization;
    }

    public double getThroughput() {
        return throughput;
    }

    public int getTotalTime() {
        return totalTime;
    }

    public int getBusyTime() {
        return busyTime;
    }
}
