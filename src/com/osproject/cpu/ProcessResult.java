package com.osproject.cpu;

/**
 * Computed scheduling metrics for a single CPU process.
 */
public final class ProcessResult {
    private final int pid;
    private final int arrivalTime;
    private final int burstTime;
    private final int completionTime;
    private final int turnaroundTime;
    private final int waitingTime;
    private final int responseTime;

    public ProcessResult(
            int pid,
            int arrivalTime,
            int burstTime,
            int completionTime,
            int turnaroundTime,
            int waitingTime,
            int responseTime) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.completionTime = completionTime;
        this.turnaroundTime = turnaroundTime;
        this.waitingTime = waitingTime;
        this.responseTime = responseTime;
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

    public int getCompletionTime() {
        return completionTime;
    }

    public int getTurnaroundTime() {
        return turnaroundTime;
    }

    public int getWaitingTime() {
        return waitingTime;
    }

    public int getResponseTime() {
        return responseTime;
    }
}
