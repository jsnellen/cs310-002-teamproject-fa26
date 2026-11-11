package edu.jsu.mcis.cs310.tas_fa26;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single time clock punch made by an employee. Stores the
 * original timestamp and, once adjusted, the timestamp after the shift's
 * rules have been applied.
 */
public class Punch {
    
    /** The unique ID of the punch, or null if it has not been saved yet. */
    private Integer id;
    /** The ID of the terminal where the punch was made. */
    private int terminalid;
    /** The badge of the employee who made the punch. */
    private Badge badge;
    /** The original date and time of the punch. */
    private LocalDateTime originaltimestamp;
    /** The type of punch (clock in, clock out, or time out). */
    private EventType punchtype;
    /** The date and time of the punch after adjustment, or null if not adjusted. */
    private LocalDateTime adjustedtimestamp;
    /** The type of adjustment made to the punch, or null if not adjusted. */
    private PunchAdjustmentType adjustmenttype;

    /**
     * Creates a punch from an existing record.
     *
     * @param id the unique ID of the punch
     * @param terminalid the ID of the terminal where the punch was made
     * @param badge the badge of the employee who made the punch
     * @param timestamp the original date and time of the punch
     * @param eventtype the type of punch
     */
    public Punch(Integer id, int terminalid, Badge badge, LocalDateTime timestamp, EventType eventtype) {
        this.id = id;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = timestamp;
        this.punchtype = eventtype;
        this.adjustedtimestamp = null;
        this.adjustmenttype = null;
    }
    
    /**
     * Creates a new punch timestamped with the current date and time.
     * The ID is null until the punch is saved to the database.
     *
     * @param terminalid the ID of the terminal where the punch was made
     * @param badge the badge of the employee who made the punch
     * @param punchtype the type of punch
     */
    public Punch(int terminalid, Badge badge, EventType punchtype) {
        this.id = null;
        this.terminalid = terminalid;
        this.badge = badge;
        this.punchtype = punchtype;
        this.originaltimestamp = LocalDateTime.now().withNano(0);
        this.adjustedtimestamp = null;
        this.adjustmenttype = null;
    }

    /**
     * Returns the ID of the punch.
     *
     * @return the punch ID, or null if the punch has not been saved
     */
    public Integer getId() {
        return id;
    }

    /**
     * Returns the ID of the terminal where the punch was made.
     *
     * @return the terminal ID
     */
    public int getTerminalid() {
        return terminalid;
    }

    /**
     * Returns the badge of the employee who made the punch.
     *
     * @return the badge
     */
    public Badge getBadge() {
        return badge;
    }

    /**
     * Returns the original date and time of the punch.
     *
     * @return the original timestamp
     */
    public LocalDateTime getOriginaltimestamp() {
        return originaltimestamp;
    }

    /**
     * Returns the type of punch.
     *
     * @return the punch type
     */
    public EventType getPunchtype() {
        return punchtype;
    }

    /**
     * Returns the adjusted date and time of the punch.
     *
     * @return the adjusted timestamp, or null if the punch has not been adjusted
     */
    public LocalDateTime getAdjustedtimestamp() {
        return adjustedtimestamp;
    }

    /**
     * Returns the type of adjustment made to the punch.
     *
     * @return the adjustment type, or null if the punch has not been adjusted
     */
    public PunchAdjustmentType getAdjustmenttype() {
        return adjustmenttype;
    }

    /**
     * Adjusts the punch to the rules of the given shift and stores the
     * adjusted timestamp and adjustment type. Time-out punches are not
     * adjusted, and weekend punches are only rounded to the round interval.
     * On weekdays, clock-in and clock-out punches near the shift start, shift
     * stop, or lunch break are moved to those times (or by the dock penalty
     * if outside the grace period). Any other punch is rounded to the
     * nearest round interval.
     *
     * @param s the shift whose rules are applied
     */
    public void adjust(Shift s) {

        LocalDateTime ts = originaltimestamp.withNano(0);
        LocalTime punchTime = ts.toLocalTime();
        DayOfWeek day = ts.getDayOfWeek();

        int interval = s.getRoundInterval();
        int grace = s.getGracePeriod();
        int dock = s.getDockPenalty();

        LocalTime shiftStart = s.getShiftStart();
        LocalTime shiftStop = s.getShiftStop();
        LocalTime lunchStart = s.getLunchStart();
        LocalTime lunchStop = s.getLunchStop();

        adjustedtimestamp = ts.withSecond(0).withNano(0);
        adjustmenttype = PunchAdjustmentType.NONE;

        if (punchtype == EventType.TIME_OUT) {
            adjustedtimestamp = ts.withSecond(0).withNano(0);
            adjustmenttype = PunchAdjustmentType.NONE;
            return;
        }

        boolean weekend = (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY);

        if (weekend) {
            adjustedtimestamp = roundToInterval(ts, interval);
            adjustmenttype = getIntervalAdjustmentType(ts, adjustedtimestamp, interval);
            return;
        }

        if (punchtype == EventType.CLOCK_IN) {

            if (!punchTime.isBefore(shiftStart.minusMinutes(interval)) && punchTime.isBefore(shiftStart)) {
                adjustedtimestamp = ts.withHour(shiftStart.getHour())
                                      .withMinute(shiftStart.getMinute())
                                      .withSecond(0)
                                      .withNano(0);
                adjustmenttype = PunchAdjustmentType.SHIFT_START;
                return;
            }

            if (!punchTime.isBefore(shiftStart) && !punchTime.isAfter(shiftStart.plusMinutes(grace))) {
                adjustedtimestamp = ts.withHour(shiftStart.getHour())
                                      .withMinute(shiftStart.getMinute())
                                      .withSecond(0)
                                      .withNano(0);
                adjustmenttype = PunchAdjustmentType.SHIFT_START;
                return;
            }

            if (punchTime.isAfter(shiftStart.plusMinutes(grace)) &&
                !punchTime.isAfter(shiftStart.plusMinutes(dock))) {
                LocalTime dockTime = shiftStart.plusMinutes(dock);
                adjustedtimestamp = ts.withHour(dockTime.getHour())
                                      .withMinute(dockTime.getMinute())
                                      .withSecond(0)
                                      .withNano(0);
                adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;
                return;
            }

            if (!punchTime.isBefore(lunchStart) && punchTime.isBefore(lunchStop)) {
                adjustedtimestamp = ts.withHour(lunchStop.getHour())
                                      .withMinute(lunchStop.getMinute())
                                      .withSecond(0)
                                      .withNano(0);
                adjustmenttype = PunchAdjustmentType.LUNCH_STOP;
                return;
            }
        }

        if (punchtype == EventType.CLOCK_OUT) {
            
            if (!punchTime.isBefore(lunchStart) && punchTime.isBefore(lunchStop)) {
                adjustedtimestamp = ts.withHour(lunchStart.getHour())
                                      .withMinute(lunchStart.getMinute())
                                      .withSecond(0)
                                      .withNano(0);
                adjustmenttype = PunchAdjustmentType.LUNCH_START;
                return;
            }

            if (punchTime.isBefore(shiftStop) && !punchTime.isBefore(shiftStop.minusMinutes(grace))) {
                adjustedtimestamp = ts.withHour(shiftStop.getHour())
                                      .withMinute(shiftStop.getMinute())
                                      .withSecond(0)
                                      .withNano(0);
                adjustmenttype = PunchAdjustmentType.SHIFT_STOP;
                return;
            }

            if (punchTime.isBefore(shiftStop.minusMinutes(grace)) &&
                !punchTime.isBefore(shiftStop.minusMinutes(dock))) {
                LocalTime dockTime = shiftStop.minusMinutes(dock);
                adjustedtimestamp = ts.withHour(dockTime.getHour())
                                      .withMinute(dockTime.getMinute())
                                      .withSecond(0)
                                      .withNano(0);
                adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;
                return;
            }

            if (punchTime.isAfter(shiftStop) && !punchTime.isAfter(shiftStop.plusMinutes(interval))) {
                adjustedtimestamp = ts.withHour(shiftStop.getHour())
                                      .withMinute(shiftStop.getMinute())
                                      .withSecond(0)
                                      .withNano(0);
                adjustmenttype = PunchAdjustmentType.SHIFT_STOP;
                return;
            }
        }

      
        adjustedtimestamp = roundToInterval(ts, interval);
        adjustmenttype = getIntervalAdjustmentType(ts, adjustedtimestamp, interval);
    }
    
    /**
     * Rounds a date and time to the nearest interval of minutes past the
     * hour. Exact halfway points round up.
     *
     * @param dt the date and time to round
     * @param interval the interval, in minutes, to round to
     * @return the rounded date and time, with seconds set to zero
     */
    private LocalDateTime roundToInterval(LocalDateTime dt, int interval) {

        int minute = dt.getMinute();
        int second = dt.getSecond();

        int totalSecondsPastHour = minute * 60 + second;
        int intervalSeconds = interval * 60;

        int remainder = totalSecondsPastHour % intervalSeconds;
        int downSeconds = totalSecondsPastHour - remainder;
        int upSeconds = downSeconds + intervalSeconds;

        LocalDateTime base = dt.withMinute(0).withSecond(0).withNano(0);

        if (remainder == 0) {
            return base.plusSeconds(totalSecondsPastHour);
        }

        if (remainder < (intervalSeconds / 2.0)) {
            return base.plusSeconds(downSeconds);
        }
        else {
            return base.plusSeconds(upSeconds);
        }
    
    }
  

    /**
     * Determines whether rounding actually changed a punch.
     *
     * @param original the original date and time of the punch
     * @param adjusted the rounded date and time of the punch
     * @param interval the round interval, in minutes
     * @return NONE if the punch was already on an interval, otherwise INTERVAL_ROUND
     */
    private PunchAdjustmentType getIntervalAdjustmentType(LocalDateTime original, LocalDateTime adjusted, int interval) {

        LocalDateTime cleaned = original.withSecond(0).withNano(0);

        if (cleaned.equals(adjusted) && cleaned.getMinute() % interval == 0) {
            return PunchAdjustmentType.NONE;
        }

        return PunchAdjustmentType.INTERVAL_ROUND;
    }

    /**
     * Returns a string with the badge ID, punch type, and original timestamp.
     *
     * @return the formatted original punch string
     */
    public String printOriginal() {
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");
        
        StringBuilder sb = new StringBuilder();
        
        sb.append('#');
        sb.append(badge.getId());
        sb.append(' ').append(punchtype);
        sb.append(": ").append(dtf.format(originaltimestamp));
        
        return sb.toString().toUpperCase().trim();
    }
    
    /**
     * Returns a string with the badge ID, punch type, adjusted timestamp,
     * and adjustment type.
     *
     * @return the formatted adjusted punch string
     */
    public String printAdjusted() {

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");

        StringBuilder sb = new StringBuilder();

        sb.append('#');
        sb.append(badge.getId());
        sb.append(' ').append(punchtype);
        sb.append(": ").append(dtf.format(adjustedtimestamp));

        String mainText = sb.toString().toUpperCase();

        sb = new StringBuilder();
        sb.append(mainText);
        sb.append(" (").append(adjustmenttype).append(")");

        return sb.toString().trim();
    }
    
    /**
     * Returns a string representation of the punch, using its original
     * timestamp.
     *
     * @return the formatted original punch string
     */
    @Override
    public String toString() {
        return printOriginal();
    }
}