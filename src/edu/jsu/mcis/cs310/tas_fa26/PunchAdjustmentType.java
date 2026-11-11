package edu.jsu.mcis.cs310.tas_fa26;

/**
 * Represents the kind of adjustment made to a punch when it is adjusted
 * to the rules of a shift.
 */
public enum PunchAdjustmentType {

    /** No adjustment was needed. */
    NONE("None"),
    /** The punch was moved to the start of the shift. */
    SHIFT_START("Shift Start"),
    /** The punch was moved to the end of the shift. */
    SHIFT_STOP("Shift Stop"),
    /** The punch was moved by the shift's dock penalty. */
    SHIFT_DOCK("Shift Dock"),
    /** The punch was moved to the start of the lunch break. */
    LUNCH_START("Lunch Start"),
    /** The punch was moved to the end of the lunch break. */
    LUNCH_STOP("Lunch Stop"),
    /** The punch was rounded to the nearest round interval. */
    INTERVAL_ROUND("Interval Round");

    /** The readable description of the adjustment type. */
    private final String description;

    /**
     * Creates an adjustment type with the given description.
     *
     * @param d the description of the adjustment type
     */
    private PunchAdjustmentType(String d) {
        description = d;
    }

    /**
     * Returns the readable description of the adjustment type.
     *
     * @return the description of the adjustment type
     */
    @Override
    public String toString() {
        return description;
    }

}
