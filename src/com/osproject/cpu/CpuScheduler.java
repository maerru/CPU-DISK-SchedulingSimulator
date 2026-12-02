package com.osproject.cpu;

import java.util.List;

/**
 * Shared interface for all CPU scheduling algorithms.
 */
public interface CpuScheduler {
    String getName();

    String getShortName();

    String getOwner();

    String getDescription();

    CpuSimulationResult schedule(List<CpuProcess> processes);
}
