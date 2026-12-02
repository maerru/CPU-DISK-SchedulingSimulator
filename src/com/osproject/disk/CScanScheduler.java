package com.osproject.disk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * C-SCAN (Circular SCAN) Disk Scheduling Algorithm.
 * Owner: Manoah Linuel Dane
 */
public class CScanScheduler implements DiskScheduler {

    @Override
    public String getName() {
        return "C-SCAN (Circular SCAN) Disk Scheduling";
    }

    @Override
    public String getShortName() {
        return "C-SCAN";
    }

    @Override
    public String getOwner() {
        return "Manoah Linuel Dane";
    }

    @Override
    public String getDescription() {
        return "Moves the disk arm in one direction to the physical end of the disk, jumps back "
                + "to the opposite end (counted in total movement), and continues in the same direction.";
    }

    @Override
    public DiskSimulationResult schedule(DiskRequestInput input) {
        if (input == null) {
            throw new IllegalArgumentException("Disk request input cannot be null.");
        }

        int head = input.getInitialHead();
        int maxCylinder = input.getDiskSize() - 1;
        DiskDirection direction = input.getDirection();

        List<Integer> lower = new ArrayList<Integer>();
        List<Integer> upper = new ArrayList<Integer>();

        for (int req : input.getRequests()) {
            if (direction == DiskDirection.UP) {
                if (req >= head) {
                    upper.add(req);
                } else {
                    lower.add(req);
                }
            } else {
                if (req <= head) {
                    lower.add(req);
                } else {
                    upper.add(req);
                }
            }
        }

        List<Integer> seekSequence = new ArrayList<Integer>();
        List<DiskStep> steps = new ArrayList<DiskStep>();
        seekSequence.add(head);

        int current = head;
        int totalMovement = 0;

        if (direction == DiskDirection.UP) {
            Collections.sort(upper);
            Collections.sort(lower);

            for (int target : upper) {
                totalMovement += ScanScheduler.recordStep(
                        seekSequence, steps, current, target, DiskStep.StepType.REQUEST);
                current = target;
            }
            if (!lower.isEmpty()) {
                if (current != maxCylinder) {
                    totalMovement += ScanScheduler.recordStep(
                            seekSequence, steps, current, maxCylinder, DiskStep.StepType.BOUNDARY);
                    current = maxCylinder;
                }
                totalMovement += ScanScheduler.recordStep(
                        seekSequence, steps, current, 0, DiskStep.StepType.RETURN_JUMP);
                current = 0;

                for (int target : lower) {
                    totalMovement += ScanScheduler.recordStep(
                            seekSequence, steps, current, target, DiskStep.StepType.REQUEST);
                    current = target;
                }
            }
        } else {
            Collections.sort(lower, Collections.reverseOrder());
            Collections.sort(upper, Collections.reverseOrder());

            for (int target : lower) {
                totalMovement += ScanScheduler.recordStep(
                        seekSequence, steps, current, target, DiskStep.StepType.REQUEST);
                current = target;
            }
            if (!upper.isEmpty()) {
                if (current != 0) {
                    totalMovement += ScanScheduler.recordStep(
                            seekSequence, steps, current, 0, DiskStep.StepType.BOUNDARY);
                    current = 0;
                }
                totalMovement += ScanScheduler.recordStep(
                        seekSequence, steps, current, maxCylinder, DiskStep.StepType.RETURN_JUMP);
                current = maxCylinder;

                for (int target : upper) {
                    totalMovement += ScanScheduler.recordStep(
                            seekSequence, steps, current, target, DiskStep.StepType.REQUEST);
                    current = target;
                }
            }
        }

        double avgSeek = totalMovement / (double) input.getRequests().size();
        return new DiskSimulationResult(
                seekSequence,
                steps,
                totalMovement,
                avgSeek,
                input.getDiskSize(),
                head,
                input.getRequests().size(),
                direction);
    }
}
