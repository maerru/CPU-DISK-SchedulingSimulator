package com.osproject.data;

import com.osproject.cpu.CpuProcess;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Named CPU scheduling problem set.
 */
public final class CpuProblemSet {
    private final String name;
    private final List<CpuProcess> processes;

    public CpuProblemSet(String name, List<CpuProcess> processes) {
        this.name = name;
        this.processes = Collections.unmodifiableList(new ArrayList<CpuProcess>(processes));
    }

    public String getName() {
        return name;
    }

    public List<CpuProcess> getProcesses() {
        return processes;
    }

    @Override
    public String toString() {
        return name + " (" + processes.size() + " processes)";
    }
}
