package edu.jsu.mcis.cs310.tas_fa26;

/**
 * Represents the type of event recorded by a punch.
 */
public enum EventType {

    /** An employee clocking out. */
    CLOCK_OUT("CLOCK OUT"),
    /** An employee clocking in. */
    CLOCK_IN("CLOCK IN"),
    /** A time-out event. */
    TIME_OUT("TIME OUT");

    /** The readable description of the event type. */
    private final String description;

    /**
     * Creates an event type with the given description.
     *
     * @param d the description of the event type
     */
    private EventType(String d) {
        description = d;
    }

    /**
     * Returns the readable description of the event type.
     *
     * @return the description of the event type
     */
    @Override
    public String toString() {
        return description;
    }

}
