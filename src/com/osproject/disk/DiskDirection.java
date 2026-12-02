package com.osproject.disk;

/**
 * Initial sweep direction for SCAN and C-SCAN disk scheduling.
 */
public enum DiskDirection {
    UP("Up / High (Toward N-1)"),
    DOWN("Down / Low (Toward 0)");

    private final String label;

    DiskDirection(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
