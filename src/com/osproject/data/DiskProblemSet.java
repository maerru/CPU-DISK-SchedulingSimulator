package com.osproject.data;

import com.osproject.disk.DiskRequestInput;

/**
 * Named Disk scheduling problem set.
 */
public final class DiskProblemSet {
    private final String name;
    private final DiskRequestInput input;

    public DiskProblemSet(String name, DiskRequestInput input) {
        this.name = name;
        this.input = input;
    }

    public String getName() {
        return name;
    }

    public DiskRequestInput getInput() {
        return input;
    }

    @Override
    public String toString() {
        return name + " (" + input.getRequests().size() + " requests, head=" + input.getInitialHead() + ")";
    }
}
