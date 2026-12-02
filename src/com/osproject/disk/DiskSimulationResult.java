package com.osproject.disk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Aggregated output of a disk scheduling simulation.
 */
public final class DiskSimulationResult {
    private final List<Integer> seekSequence;
    private final List<DiskStep> steps;
    private final int totalHeadMovement;
    private final double averageSeekDistance;
    private final int diskSize;
    private final int initialHead;
    private final int requestCount;
    private final DiskDirection direction;

    public DiskSimulationResult(
            List<Integer> seekSequence,
            List<DiskStep> steps,
            int totalHeadMovement,
            double averageSeekDistance,
            int diskSize,
            int initialHead,
            int requestCount,
            DiskDirection direction) {
        this.seekSequence = Collections.unmodifiableList(new ArrayList<Integer>(seekSequence));
        this.steps = Collections.unmodifiableList(new ArrayList<DiskStep>(steps));
        this.totalHeadMovement = totalHeadMovement;
        this.averageSeekDistance = averageSeekDistance;
        this.diskSize = diskSize;
        this.initialHead = initialHead;
        this.requestCount = requestCount;
        this.direction = direction;
    }

    public List<Integer> getSeekSequence() {
        return seekSequence;
    }

    public List<DiskStep> getSteps() {
        return steps;
    }

    public int getTotalHeadMovement() {
        return totalHeadMovement;
    }

    public double getAverageSeekDistance() {
        return averageSeekDistance;
    }

    public int getDiskSize() {
        return diskSize;
    }

    public int getInitialHead() {
        return initialHead;
    }

    public int getRequestCount() {
        return requestCount;
    }

    public DiskDirection getDirection() {
        return direction;
    }
}
