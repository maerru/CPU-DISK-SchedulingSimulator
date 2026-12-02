package com.osproject.cpu;

/**
 * Represents a contiguous execution or idle interval in the CPU Gantt chart.
 */
public final class GanttSegment {
    public static final int IDLE_PID = -1;

    private final int pid;
    private final int startTime;
    private final int endTime;

    public GanttSegment(int pid, int startTime, int endTime) {
        if (endTime < startTime) {
            throw new IllegalArgumentException("End time cannot be less than start time.");
        }
        this.pid = pid;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public int getPid() {
        return pid;
    }

    public int getStartTime() {
        return startTime;
    }

    public int getEndTime() {
        return endTime;
    }

    public boolean isIdle() {
        return pid == IDLE_PID;
    }

    public int getDuration() {
        return endTime - startTime;
    }

    public String getLabel() {
        return isIdle() ? "IDLE" : "P" + pid;
    }
}
