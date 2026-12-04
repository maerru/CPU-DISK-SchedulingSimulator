package com.osproject.test;

import com.osproject.cpu.CpuProcess;
import com.osproject.cpu.CpuSimulationResult;
import com.osproject.cpu.GanttSegment;
import com.osproject.cpu.ProcessResult;
import com.osproject.cpu.SjfScheduler;
import com.osproject.cpu.SrtfScheduler;
import com.osproject.data.SampleData;
import com.osproject.disk.CScanScheduler;
import com.osproject.disk.DiskDirection;
import com.osproject.disk.DiskRequestInput;
import com.osproject.disk.DiskSimulationResult;
import com.osproject.disk.DiskStep;
import com.osproject.disk.ScanScheduler;
import java.util.Arrays;
import java.util.List;

/**
 * Self-contained verification suite checking all scheduling algorithms against hand-calculated results.
 */
public final class AlgorithmVerificationTest {

    private static int passed = 0;

    private AlgorithmVerificationTest() {
    }

    public static void main(String[] args) {
        testSjfStandard();
        testSjfIdleAndTies();
        testSrtfStandard();
        testSrtfEqualRemainingNoPreemption();
        testScanSilberschatzDownAndUp();
        testScanDuplicatesAndOneSide();
        testCScanSilberschatzUpAndDown();
        testRandomGenerators();

        System.out.println("ALL VERIFICATION TESTS PASSED (" + passed + " assertions checked).");
    }

    private static void testSjfStandard() {
        SjfScheduler sjf = new SjfScheduler();
        List<CpuProcess> input = Arrays.asList(
                new CpuProcess(1, 0, 7),
                new CpuProcess(2, 2, 4),
                new CpuProcess(3, 4, 1),
                new CpuProcess(4, 5, 4));
        CpuSimulationResult res = sjf.schedule(input);

        assertClose(4.0, res.getAvgWaitingTime(), "SJF avg waiting");
        assertClose(8.0, res.getAvgTurnaroundTime(), "SJF avg turnaround");
        assertClose(4.0, res.getAvgResponseTime(), "SJF avg response");
        assertClose(100.0, res.getCpuUtilization(), "SJF utilization");
        assertClose(0.25, res.getThroughput(), "SJF throughput");
        assertEquals(4, res.getGanttSegments().size(), "SJF gantt count");
    }

    private static void testSjfIdleAndTies() {
        SjfScheduler sjf = new SjfScheduler();
        List<CpuProcess> input = Arrays.asList(
                new CpuProcess(2, 2, 3),
                new CpuProcess(1, 2, 3),
                new CpuProcess(3, 10, 2));
        CpuSimulationResult res = sjf.schedule(input);

        List<GanttSegment> gantt = res.getGanttSegments();
        assertEquals(5, gantt.size(), "SJF idle gantt count");
        assertTrue(gantt.get(0).isIdle(), "First segment is IDLE");
        assertEquals(0, gantt.get(0).getStartTime(), "Idle start");
        assertEquals(2, gantt.get(0).getEndTime(), "Idle end");
        assertEquals(1, gantt.get(1).getPid(), "PID 1 wins tie over PID 2");
        assertEquals(2, gantt.get(2).getPid(), "PID 2 runs second");
        assertTrue(gantt.get(3).isIdle(), "Mid-run IDLE");
        assertEquals(3, gantt.get(4).getPid(), "PID 3 runs last");
        assertEquals(12, res.getTotalTime(), "Total time");
        assertEquals(8, res.getBusyTime(), "Busy time");
    }

    private static void testSrtfStandard() {
        SrtfScheduler srtf = new SrtfScheduler();
        List<CpuProcess> input = Arrays.asList(
                new CpuProcess(1, 0, 8),
                new CpuProcess(2, 1, 4),
                new CpuProcess(3, 2, 9),
                new CpuProcess(4, 3, 5));
        CpuSimulationResult res = srtf.schedule(input);

        assertClose(6.5, res.getAvgWaitingTime(), "SRTF avg waiting");
        assertClose(13.0, res.getAvgTurnaroundTime(), "SRTF avg turnaround");
        assertClose(4.25, res.getAvgResponseTime(), "SRTF avg response");
        assertClose(100.0, res.getCpuUtilization(), "SRTF utilization");

        ProcessResult p1 = res.getProcessResults().get(0);
        assertEquals(17, p1.getCompletionTime(), "SRTF P1 CT");
        assertEquals(9, p1.getWaitingTime(), "SRTF P1 WT");
        assertEquals(0, p1.getResponseTime(), "SRTF P1 RT");
    }

    private static void testSrtfEqualRemainingNoPreemption() {
        SrtfScheduler srtf = new SrtfScheduler();
        List<CpuProcess> input = Arrays.asList(
                new CpuProcess(1, 0, 5),
                new CpuProcess(2, 2, 3));
        CpuSimulationResult res = srtf.schedule(input);

        List<GanttSegment> gantt = res.getGanttSegments();
        assertEquals(2, gantt.size(), "No preemption on equal remaining time");
        assertEquals(1, gantt.get(0).getPid(), "P1 runs first");
        assertEquals(5, gantt.get(0).getEndTime(), "P1 completes at 5");
        assertEquals(2, gantt.get(1).getPid(), "P2 runs second");
        assertEquals(8, gantt.get(1).getEndTime(), "P2 completes at 8");
    }

    private static void testScanSilberschatzDownAndUp() {
        ScanScheduler scan = new ScanScheduler();
        List<Integer> queue = Arrays.asList(98, 183, 37, 122, 14, 124, 65, 67);

        DiskSimulationResult down = scan.schedule(new DiskRequestInput(queue, 53, 200, DiskDirection.DOWN));
        assertEquals(236, down.getTotalHeadMovement(), "SCAN DOWN total movement");
        assertEquals(Arrays.asList(53, 37, 14, 0, 65, 67, 98, 122, 124, 183), down.getSeekSequence(), "SCAN DOWN seq");

        DiskSimulationResult up = scan.schedule(new DiskRequestInput(queue, 53, 200, DiskDirection.UP));
        assertEquals(331, up.getTotalHeadMovement(), "SCAN UP total movement");
        assertEquals(Arrays.asList(53, 65, 67, 98, 122, 124, 183, 199, 37, 14), up.getSeekSequence(), "SCAN UP seq");
    }

    private static void testScanDuplicatesAndOneSide() {
        ScanScheduler scan = new ScanScheduler();
        DiskSimulationResult dup = scan.schedule(
                new DiskRequestInput(Arrays.asList(50, 50, 100), 50, 200, DiskDirection.UP));
        assertEquals(50, dup.getTotalHeadMovement(), "SCAN duplicates movement");
        assertEquals(Arrays.asList(50, 50, 50, 100), dup.getSeekSequence(), "SCAN duplicates sequence");

        DiskSimulationResult oneSide = scan.schedule(
                new DiskRequestInput(Arrays.asList(60, 80, 100), 50, 200, DiskDirection.UP));
        assertEquals(50, oneSide.getTotalHeadMovement(), "SCAN one-side movement");
        assertEquals(Arrays.asList(50, 60, 80, 100), oneSide.getSeekSequence(), "SCAN one-side sequence");
    }

    private static void testCScanSilberschatzUpAndDown() {
        CScanScheduler cscan = new CScanScheduler();
        List<Integer> queue = Arrays.asList(98, 183, 37, 122, 14, 124, 65, 67);

        DiskSimulationResult up = cscan.schedule(new DiskRequestInput(queue, 53, 200, DiskDirection.UP));
        assertEquals(382, up.getTotalHeadMovement(), "C-SCAN UP total movement");
        assertEquals(
                Arrays.asList(53, 65, 67, 98, 122, 124, 183, 199, 0, 14, 37),
                up.getSeekSequence(),
                "C-SCAN UP seq");

        boolean hasReturnJump = false;
        for (DiskStep step : up.getSteps()) {
            if (step.getType() == DiskStep.StepType.RETURN_JUMP) {
                hasReturnJump = true;
                assertEquals(199, step.getMovement(), "Return jump movement is N-1");
            }
        }
        assertTrue(hasReturnJump, "C-SCAN UP includes RETURN_JUMP step");

        DiskSimulationResult down = cscan.schedule(new DiskRequestInput(queue, 53, 200, DiskDirection.DOWN));
        assertEquals(386, down.getTotalHeadMovement(), "C-SCAN DOWN total movement");
        assertEquals(
                Arrays.asList(53, 37, 14, 0, 199, 183, 124, 122, 98, 67, 65),
                down.getSeekSequence(),
                "C-SCAN DOWN seq");
    }

    private static void testRandomGenerators() {
        SjfScheduler sjf = new SjfScheduler();
        SrtfScheduler srtf = new SrtfScheduler();
        ScanScheduler scan = new ScanScheduler();
        CScanScheduler cscan = new CScanScheduler();

        for (int i = 0; i < 10; i++) {
            List<CpuProcess> cpuSet = SampleData.generateRandomCpuSet();
            assertTrue(cpuSet.size() >= 5 && cpuSet.size() <= 10, "Random CPU count in [5, 10]");
            assertTrue(sjf.schedule(cpuSet).getTotalTime() > 0, "SJF schedules random set");
            assertTrue(srtf.schedule(cpuSet).getTotalTime() > 0, "SRTF schedules random set");

            DiskRequestInput diskSet = SampleData.generateRandomDiskSet(200);
            assertTrue(diskSet.getRequests().size() >= 8 && diskSet.getRequests().size() <= 16,
                    "Random Disk count in [8, 16]");
            assertTrue(scan.schedule(diskSet).getTotalHeadMovement() >= 0, "SCAN schedules random set");
            assertTrue(cscan.schedule(diskSet).getTotalHeadMovement() >= 0, "C-SCAN schedules random set");
        }
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + ": expected=" + expected + ", actual=" + actual);
        }
        passed++;
    }

    private static void assertClose(double expected, double actual, String label) {
        if (Math.abs(expected - actual) > 1e-4) {
            throw new AssertionError(label + ": expected=" + expected + ", actual=" + actual);
        }
        passed++;
    }

    private static void assertTrue(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError(label + ": expected true");
        }
        passed++;
    }
}
