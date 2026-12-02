package com.osproject.disk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable input parameters for a disk scheduling simulation.
 */
public final class DiskRequestInput {
    private final List<Integer> requests;
    private final int initialHead;
    private final int diskSize;
    private final DiskDirection direction;

    public DiskRequestInput(
            List<Integer> requests,
            int initialHead,
            int diskSize,
            DiskDirection direction) {
        if (diskSize < 2) {
            throw new IllegalArgumentException("Disk size must be at least 2.");
        }
        if (initialHead < 0 || initialHead >= diskSize) {
            throw new IllegalArgumentException(
                    "Initial head must be between 0 and " + (diskSize - 1) + ".");
        }
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("At least one cylinder request is required.");
        }
        for (Integer r : requests) {
            if (r == null || r < 0 || r >= diskSize) {
                throw new IllegalArgumentException(
                        "All cylinder requests must be between 0 and " + (diskSize - 1) + ".");
            }
        }
        if (direction == null) {
            throw new IllegalArgumentException("Initial direction must be specified.");
        }

        this.requests = Collections.unmodifiableList(new ArrayList<Integer>(requests));
        this.initialHead = initialHead;
        this.diskSize = diskSize;
        this.direction = direction;
    }

    public List<Integer> getRequests() {
        return requests;
    }

    public int getInitialHead() {
        return initialHead;
    }

    public int getDiskSize() {
        return diskSize;
    }

    public DiskDirection getDirection() {
        return direction;
    }
}
