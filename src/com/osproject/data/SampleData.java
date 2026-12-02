package com.osproject.data;

import com.osproject.cpu.CpuProcess;
import com.osproject.disk.DiskDirection;
import com.osproject.disk.DiskRequestInput;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Centralized textbook sample problem sets, randomized generators,
 * and in-memory custom problem set storage.
 */
public final class SampleData {

    private static final Random RANDOM = new Random();
    private static final List<CpuProblemSet> CUSTOM_CPU_SETS = new ArrayList<CpuProblemSet>();
    private static final List<DiskProblemSet> CUSTOM_DISK_SETS = new ArrayList<DiskProblemSet>();

    private SampleData() {
    }

    public static List<CpuProcess> getSjfSampleProcesses() {
        return Arrays.asList(
                new CpuProcess(1, 0, 7),
                new CpuProcess(2, 2, 4),
                new CpuProcess(3, 4, 1),
                new CpuProcess(4, 5, 4),
                new CpuProcess(5, 6, 3));
    }

    public static List<CpuProcess> getSrtfSampleProcesses() {
        return Arrays.asList(
                new CpuProcess(1, 0, 8),
                new CpuProcess(2, 1, 4),
                new CpuProcess(3, 2, 9),
                new CpuProcess(4, 3, 5));
    }

    public static DiskRequestInput getScanSampleInput() {
        return new DiskRequestInput(
                Arrays.asList(98, 183, 37, 122, 14, 124, 65, 67),
                53,
                200,
                DiskDirection.DOWN);
    }

    public static DiskRequestInput getCScanSampleInput() {
        return new DiskRequestInput(
                Arrays.asList(98, 183, 37, 122, 14, 124, 65, 67),
                53,
                200,
                DiskDirection.UP);
    }

    /**
     * Generates 5 to 10 random valid CPU processes (PIDs 1..n, AT 0..12, BT 1..12).
     */
    public static List<CpuProcess> generateRandomCpuSet() {
        int count = 5 + RANDOM.nextInt(6); // 5..10
        List<CpuProcess> list = new ArrayList<CpuProcess>(count);
        for (int pid = 1; pid <= count; pid++) {
            int arrival = (pid == 1 && RANDOM.nextBoolean()) ? 0 : RANDOM.nextInt(13);
            int burst = 1 + RANDOM.nextInt(12);
            list.add(new CpuProcess(pid, arrival, burst));
        }
        return list;
    }

    /**
     * Generates 8 to 16 random valid cylinder requests in 0..(diskSize - 1).
     */
    public static DiskRequestInput generateRandomDiskSet(int diskSize) {
        int effectiveSize = diskSize >= 2 ? diskSize : 200;
        int count = 8 + RANDOM.nextInt(9); // 8..16
        List<Integer> requests = new ArrayList<Integer>(count);
        for (int i = 0; i < count; i++) {
            requests.add(RANDOM.nextInt(effectiveSize));
        }
        int initialHead = RANDOM.nextInt(effectiveSize);
        DiskDirection direction = RANDOM.nextBoolean() ? DiskDirection.UP : DiskDirection.DOWN;
        return new DiskRequestInput(requests, initialHead, effectiveSize, direction);
    }

    public static void addCustomCpuSet(CpuProblemSet set) {
        if (set != null) {
            CUSTOM_CPU_SETS.add(set);
        }
    }

    public static List<CpuProblemSet> getCustomCpuSets() {
        return Collections.unmodifiableList(CUSTOM_CPU_SETS);
    }

    public static void addCustomDiskSet(DiskProblemSet set) {
        if (set != null) {
            CUSTOM_DISK_SETS.add(set);
        }
    }

    public static List<DiskProblemSet> getCustomDiskSets() {
        return Collections.unmodifiableList(CUSTOM_DISK_SETS);
    }
}
