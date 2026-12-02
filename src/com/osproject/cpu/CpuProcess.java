package com.osproject.cpu;

/**
 * Immutable representation of a CPU process input.
 */
public final class CpuProcess {
    private final int pid;
    private final int arrivalTime;
    private final int burstTime;

    public CpuProcess(int pid, int arrivalTime, int burstTime) {
        if (pid <= 0) {
            throw new IllegalArgumentException("PID must be a positive integer.");
        }
        if (arrivalTime < 0) {
            throw new IllegalArgumentException("Arrival time cannot be negative.");
        }
        if (burstTime <= 0) {
            throw new IllegalArgumentException("Burst time must be greater than 0.");
        }
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
    }

    public int getPid() {
        return pid;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public int getBurstTime() {
        return burstTime;
    }

    @Override
    public String toString() {
        return "P" + pid + "(AT=" + arrivalTime + ", BT=" + burstTime + ")";
    }
}
