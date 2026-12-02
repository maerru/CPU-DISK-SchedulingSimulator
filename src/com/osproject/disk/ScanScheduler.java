package com.osproject.disk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * SCAN (Elevator) Disk Scheduling Algorithm.
 * Owner: Manoah Linuel Dane
 */
public class ScanScheduler implements DiskScheduler {

    @Override
    public String getName() {
        return "SCAN (Elevator) Disk Scheduling";
    }

    @Override
    public String getShortName() {
        return "SCAN";
    }

    @Override
    public String getOwner() {
        return "Manoah Linuel Dane";
    }

    @Override
    public String getDescription() {
        return "Moves the disk arm in one direction servicing requests until it reaches the "
                + "physical end of the disk, then reverses direction to service remaining requests.";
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

        Collections.sort(upper);
        Collections.sort(lower, Collections.reverseOrder());

        List<Integer> seekSequence = new ArrayList<Integer>();
        List<DiskStep> steps = new ArrayList<DiskStep>();
        seekSequence.add(head);

        int current = head;
        int totalMovement = 0;

        if (direction == DiskDirection.UP) {
            for (int target : upper) {
                totalMovement += recordStep(seekSequence, steps, current, target, DiskStep.StepType.REQUEST);
                current = target;
            }
            if (!lower.isEmpty()) {
                if (current != maxCylinder) {
                    totalMovement += recordStep(seekSequence, steps, current, maxCylinder, DiskStep.StepType.BOUNDARY);
                    current = maxCylinder;
                }
                for (int target : lower) {
                    totalMovement += recordStep(seekSequence, steps, current, target, DiskStep.StepType.REQUEST);
                    current = target;
                }
            }
        } else {
            for (int target : lower) {
                totalMovement += recordStep(seekSequence, steps, current, target, DiskStep.StepType.REQUEST);
                current = target;
            }
            if (!upper.isEmpty()) {
                if (current != 0) {
                    totalMovement += recordStep(seekSequence, steps, current, 0, DiskStep.StepType.BOUNDARY);
                    current = 0;
                }
                for (int target : upper) {
                    totalMovement += recordStep(seekSequence, steps, current, target, DiskStep.StepType.REQUEST);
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

    static int recordStep(
            List<Integer> seekSequence,
            List<DiskStep> steps,
            int from,
            int to,
            DiskStep.StepType type) {
        DiskStep step = new DiskStep(steps.size() + 1, from, to, type);
        steps.add(step);
        seekSequence.add(to);
        return step.getMovement();
    }
}
