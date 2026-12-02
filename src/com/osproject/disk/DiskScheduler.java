package com.osproject.disk;

/**
 * Shared interface for all disk scheduling algorithms.
 */
public interface DiskScheduler {
    String getName();

    String getShortName();

    String getOwner();

    String getDescription();

    DiskSimulationResult schedule(DiskRequestInput input);
}
