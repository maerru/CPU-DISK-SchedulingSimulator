package com.osproject.disk;

/**
 * Represents a single head movement step in a disk scheduling simulation.
 */
public final class DiskStep {

    public enum StepType {
        REQUEST("Request"),
        BOUNDARY("Disk End"),
        RETURN_JUMP("Return Jump");

        private final String label;

        StepType(String label) {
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

    private final int stepNumber;
    private final int fromCylinder;
    private final int toCylinder;
    private final int movement;
    private final StepType type;

    public DiskStep(int stepNumber, int fromCylinder, int toCylinder, StepType type) {
        this.stepNumber = stepNumber;
        this.fromCylinder = fromCylinder;
        this.toCylinder = toCylinder;
        this.movement = Math.abs(toCylinder - fromCylinder);
        this.type = type;
    }

    public int getStepNumber() {
        return stepNumber;
    }

    public int getFromCylinder() {
        return fromCylinder;
    }

    public int getToCylinder() {
        return toCylinder;
    }

    public int getMovement() {
        return movement;
    }

    public StepType getType() {
        return type;
    }
}
