package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Map;

/**
 * Represents a work shift and the rules used to adjust employee punches.
 * A shift has start and stop times, a lunch break, and the round interval,
 * grace period, dock penalty, and lunch threshold that apply to it.
 *
 * @author Bishek Shrestha
 */
public class Shift {

    /** The number of minutes in one day, used for overnight shifts. */
    private static final long MINUTES_PER_DAY = 24 * 60;

    /** The unique numeric ID of the shift. */
    private final Integer id;

    /** The name or description of the shift. */
    private final String description;

    /** The time the shift starts. */
    private final LocalTime shiftStart;

    /** The time the shift ends. */
    private final LocalTime shiftStop;

    /** The time the lunch break starts. */
    private final LocalTime lunchStart;

    /** The time the lunch break ends. */
    private final LocalTime lunchStop;

    /** The interval, in minutes, that punches are rounded to. */
    private final Integer roundInterval;

    /** The number of minutes an employee may be late or early without penalty. */
    private final Integer gracePeriod;

    /** The number of minutes docked when a punch is outside the grace period. */
    private final Integer dockPenalty;

    /** The minimum number of minutes worked before a lunch break is deducted. */
    private final Integer lunchThreshold;

    /** The length of the shift, in minutes. */
    private final long shiftDuration;

    /** The length of the lunch break, in minutes. */
    private final long lunchDuration;

    /**
     * Creates a new Shift from a map of parameters. The map must contain the
     * keys "id", "description", "shiftstart", "shiftstop", "lunchstart",
     * "lunchstop", "roundinterval", "graceperiod", "dockpenalty", and
     * "lunchthreshold". Times must be in a format accepted by
     * {@link LocalTime#parse(CharSequence)} (for example, "07:00:00").
     * The shift and lunch durations are calculated automatically.
     *
     * @param params a map of shift field names to their string values
     */
    public Shift(Map<String, String> params) {

        this.id = Integer.valueOf(params.get("id"));
        this.description = params.get("description");

        this.shiftStart = LocalTime.parse(params.get("shiftstart"));
        this.shiftStop = LocalTime.parse(params.get("shiftstop"));
        this.lunchStart = LocalTime.parse(params.get("lunchstart"));
        this.lunchStop = LocalTime.parse(params.get("lunchstop"));

        this.roundInterval = Integer.valueOf(params.get("roundinterval"));
        this.gracePeriod = Integer.valueOf(params.get("graceperiod"));
        this.dockPenalty = Integer.valueOf(params.get("dockpenalty"));
        this.lunchThreshold = Integer.valueOf(params.get("lunchthreshold"));

        this.shiftDuration = minutesBetween(shiftStart, shiftStop);
        this.lunchDuration = minutesBetween(lunchStart, lunchStop);

    }

    /**
     * Calculates the number of minutes between two times. If the stop time
     * is earlier than the start time, the period is assumed to cross
     * midnight.
     *
     * @param start the starting time
     * @param stop the ending time
     * @return the number of minutes from start to stop
     */
    private static long minutesBetween(LocalTime start, LocalTime stop) {

        long minutes = ChronoUnit.MINUTES.between(start, stop);

        if (minutes < 0) {
            minutes += MINUTES_PER_DAY;
        }

        return minutes;

    }

    /**
     * Returns the unique ID of this shift.
     *
     * @return the shift ID
     */
    public Integer getId() {
        return id;
    }

    /**
     * Returns the description of this shift.
     *
     * @return the shift description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the time this shift starts.
     *
     * @return the shift start time
     */
    public LocalTime getShiftStart() {
        return shiftStart;
    }

    /**
     * Returns the time this shift ends.
     *
     * @return the shift stop time
     */
    public LocalTime getShiftStop() {
        return shiftStop;
    }

    /**
     * Returns the time the lunch break starts.
     *
     * @return the lunch start time
     */
    public LocalTime getLunchStart() {
        return lunchStart;
    }

    /**
     * Returns the time the lunch break ends.
     *
     * @return the lunch stop time
     */
    public LocalTime getLunchStop() {
        return lunchStop;
    }

    /**
     * Returns the interval, in minutes, that punches are rounded to.
     *
     * @return the round interval in minutes
     */
    public Integer getRoundInterval() {
        return roundInterval;
    }

    /**
     * Returns the grace period, in minutes.
     *
     * @return the grace period in minutes
     */
    public Integer getGracePeriod() {
        return gracePeriod;
    }

    /**
     * Returns the dock penalty, in minutes.
     *
     * @return the dock penalty in minutes
     */
    public Integer getDockPenalty() {
        return dockPenalty;
    }

    /**
     * Returns the minimum number of minutes worked before a lunch break is
     * deducted.
     *
     * @return the lunch threshold in minutes
     */
    public Integer getLunchThreshold() {
        return lunchThreshold;
    }

    /**
     * Returns the length of this shift, in minutes.
     *
     * @return the shift duration in minutes
     */
    public long getShiftDuration() {
        return shiftDuration;
    }

    /**
     * Returns the length of the lunch break, in minutes.
     *
     * @return the lunch duration in minutes
     */
    public long getLunchDuration() {
        return lunchDuration;
    }

    /**
     * Returns a string representation of this shift, including its
     * description, start and stop times, and lunch times (formatted as
     * HH:mm), along with the duration of each in minutes.
     *
     * @return a formatted string describing this shift
     */
    @Override
    public String toString() {

        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm");
        StringBuilder output = new StringBuilder();

        output.append(description).append(": ");
        output.append(shiftStart.format(timeFormat)).append(" - ");
        output.append(shiftStop.format(timeFormat));
        output.append(" (").append(shiftDuration).append(" minutes); ");
        output.append("Lunch: ");
        output.append(lunchStart.format(timeFormat)).append(" - ");
        output.append(lunchStop.format(timeFormat));
        output.append(" (").append(lunchDuration).append(" minutes)");

        return output.toString();

    }

}
