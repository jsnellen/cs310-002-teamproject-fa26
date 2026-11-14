package edu.jsu.mcis.cs310.tas_fa26;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;

/**
 * Represents a single time clock punch (clock-in, clock-out,
 * or time-out) and its adjusted time.
 */
public class Punch implements Jsonable {

    private Integer id;
    private int terminalid;
    private Badge badge;
    private LocalDateTime originaltimestamp;
    private EventType punchtype;
    private LocalDateTime adjustedtimestamp;
    private PunchAdjustmentType adjustmenttype;

    /**
     * Creates a punch loaded from the database.
     *
     * @param id the punch ID
     * @param terminalid the ID of the terminal used
     * @param badge the badge that was punched
     * @param timestamp the original time of the punch
     * @param eventtype the type of punch
     */
    public Punch(Integer id, int terminalid, Badge badge,
                 LocalDateTime timestamp, EventType eventtype) {

        this.id = id;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = timestamp;
        this.punchtype = eventtype;
        this.adjustedtimestamp = null;
        this.adjustmenttype = null;
    }

    /**
     * Creates a new punch at the current time, not yet saved.
     *
     * @param terminalid the ID of the terminal used
     * @param badge the badge that was punched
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
     * Returns the punch ID, or null if not yet saved.
     *
     * @return the punch ID, or null if not yet saved
     */
    public Integer getId() {
        return id;
    }

    /**
     * Returns the terminal ID.
     *
     * @return the terminal ID
     */
    public int getTerminalid() {
        return terminalid;
    }

    /**
     * Returns the badge that was punched.
     *
     * @return the badge that was punched
     */
    public Badge getBadge() {
        return badge;
    }

    /**
     * Returns the original time of the punch.
     *
     * @return the original time of the punch
     */
    public LocalDateTime getOriginaltimestamp() {
        return originaltimestamp;
    }

    /**
     * Returns the type of punch.
     *
     * @return the type of punch
     */
    public EventType getPunchtype() {
        return punchtype;
    }

    /**
     * Returns the adjusted time, or null if not yet adjusted.
     *
     * @return the adjusted time, or null if not yet adjusted
     */
    public LocalDateTime getAdjustedtimestamp() {
        return adjustedtimestamp;
    }

    /**
     * Returns the adjustment rule applied, or null if not yet adjusted.
     *
     * @return the adjustment rule applied, or null if not yet adjusted
     */
    public PunchAdjustmentType getAdjustmenttype() {
        return adjustmenttype;
    }

    /**
     * Adjusts the punch time using the rules of the shift's schedule
     * for that day: shift start/stop, grace period, dock penalty,
     * lunch, and interval rounding. Weekend punches and days with no
     * shift are only rounded. Time-out punches are not adjusted.
     *
     * @param s the employee's shift
     */
    public void adjust(Shift s) {

        LocalDateTime ts = originaltimestamp.withNano(0);
        LocalTime punchTime = ts.toLocalTime();
        DayOfWeek day = ts.getDayOfWeek();

        DailySchedule schedule = s.getDailySchedule(day);

        int interval = schedule.getRoundInterval();
        int grace = schedule.getGracePeriod();
        int dock = schedule.getDockPenalty();

        LocalTime shiftStart = schedule.getShiftStart();
        LocalTime shiftStop = schedule.getShiftStop();
        LocalTime lunchStart = schedule.getLunchStart();
        LocalTime lunchStop = schedule.getLunchStop();

        adjustedtimestamp = ts.withSecond(0).withNano(0);
        adjustmenttype = PunchAdjustmentType.NONE;

        if (punchtype == EventType.TIME_OUT) {
            return;
        }

        boolean weekend =
            day == DayOfWeek.SATURDAY ||
            day == DayOfWeek.SUNDAY;

        if (weekend || shiftStart.equals(shiftStop)) {

            adjustedtimestamp = roundToInterval(ts, interval);

            adjustmenttype = getIntervalAdjustmentType(
                ts, adjustedtimestamp, interval
            );

            return;
        }

        if (punchtype == EventType.CLOCK_IN) {

            if (!punchTime.isBefore(shiftStart.minusMinutes(interval))
                    && punchTime.isBefore(shiftStart)) {

                adjustedtimestamp = ts.withHour(shiftStart.getHour())
                    .withMinute(shiftStart.getMinute())
                    .withSecond(0)
                    .withNano(0);

                adjustmenttype = PunchAdjustmentType.SHIFT_START;
                return;
            }

            if (!punchTime.isBefore(shiftStart)
                    && !punchTime.isAfter(shiftStart.plusMinutes(grace))) {

                adjustedtimestamp = ts.withHour(shiftStart.getHour())
                    .withMinute(shiftStart.getMinute())
                    .withSecond(0)
                    .withNano(0);

                adjustmenttype = PunchAdjustmentType.SHIFT_START;
                return;
            }

            if (punchTime.isAfter(shiftStart.plusMinutes(grace))
                    && !punchTime.isAfter(shiftStart.plusMinutes(dock))) {

                LocalTime dockTime = shiftStart.plusMinutes(dock);

                adjustedtimestamp = ts.withHour(dockTime.getHour())
                    .withMinute(dockTime.getMinute())
                    .withSecond(0)
                    .withNano(0);

                adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;
                return;
            }

            if (!punchTime.isBefore(lunchStart)
                    && punchTime.isBefore(lunchStop)) {

                adjustedtimestamp = ts.withHour(lunchStop.getHour())
                    .withMinute(lunchStop.getMinute())
                    .withSecond(0)
                    .withNano(0);

                adjustmenttype = PunchAdjustmentType.LUNCH_STOP;
                return;
            }
        }

        if (punchtype == EventType.CLOCK_OUT) {

            if (!punchTime.isBefore(lunchStart)
                    && punchTime.isBefore(lunchStop)) {

                adjustedtimestamp = ts.withHour(lunchStart.getHour())
                    .withMinute(lunchStart.getMinute())
                    .withSecond(0)
                    .withNano(0);

                adjustmenttype = PunchAdjustmentType.LUNCH_START;
                return;
            }

            if (punchTime.isBefore(shiftStop)
                    && !punchTime.isBefore(shiftStop.minusMinutes(grace))) {

                adjustedtimestamp = ts.withHour(shiftStop.getHour())
                    .withMinute(shiftStop.getMinute())
                    .withSecond(0)
                    .withNano(0);

                adjustmenttype = PunchAdjustmentType.SHIFT_STOP;
                return;
            }

            if (punchTime.isBefore(shiftStop.minusMinutes(grace))
                    && !punchTime.isBefore(shiftStop.minusMinutes(dock))) {

                LocalTime dockTime = shiftStop.minusMinutes(dock);

                adjustedtimestamp = ts.withHour(dockTime.getHour())
                    .withMinute(dockTime.getMinute())
                    .withSecond(0)
                    .withNano(0);

                adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;
                return;
            }

            if (punchTime.isAfter(shiftStop)
                    && !punchTime.isAfter(shiftStop.plusMinutes(interval))) {

                adjustedtimestamp = ts.withHour(shiftStop.getHour())
                    .withMinute(shiftStop.getMinute())
                    .withSecond(0)
                    .withNano(0);

                adjustmenttype = PunchAdjustmentType.SHIFT_STOP;
                return;
            }
        }

        adjustedtimestamp = roundToInterval(ts, interval);

        adjustmenttype = getIntervalAdjustmentType(
            ts, adjustedtimestamp, interval
        );
    }

    /**
     * Rounds a time to the nearest interval within the hour.
     *
     * @param dt the time to round
     * @param interval the interval in minutes
     * @return the rounded time
     */
    private LocalDateTime roundToInterval(
            LocalDateTime dt, int interval) {

        int minute = dt.getMinute();
        int second = dt.getSecond();

        int totalSecondsPastHour = minute * 60 + second;
        int intervalSeconds = interval * 60;

        int remainder = totalSecondsPastHour % intervalSeconds;
        int downSeconds = totalSecondsPastHour - remainder;
        int upSeconds = downSeconds + intervalSeconds;

        LocalDateTime base = dt.withMinute(0)
            .withSecond(0)
            .withNano(0);

        if (remainder == 0) {
            return base.plusSeconds(totalSecondsPastHour);
        }

        if (remainder < intervalSeconds / 2.0) {
            return base.plusSeconds(downSeconds);
        }

        return base.plusSeconds(upSeconds);
    }

    /**
     * Decides whether rounding changed the punch.
     *
     * @param original the original time
     * @param adjusted the rounded time
     * @param interval the interval in minutes
     * @return NONE if the time was already on an interval,
     *         otherwise INTERVAL_ROUND
     */
    private PunchAdjustmentType getIntervalAdjustmentType(
            LocalDateTime original,
            LocalDateTime adjusted,
            int interval) {

        LocalDateTime cleaned = original.withSecond(0)
            .withNano(0);

        if (cleaned.equals(adjusted)
                && cleaned.getMinute() % interval == 0) {

            return PunchAdjustmentType.NONE;
        }

        return PunchAdjustmentType.INTERVAL_ROUND;
    }

    /**
     * Returns the badge, punch type, and original time as text.
     *
     * @return the original punch as a string
     */
    public String printOriginal() {

        DateTimeFormatter dtf =
            DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");

        StringBuilder sb = new StringBuilder();

        sb.append('#');
        sb.append(badge.getId());
        sb.append(' ').append(punchtype);
        sb.append(": ").append(dtf.format(originaltimestamp));

        return sb.toString().toUpperCase().trim();
    }

    /**
     * Returns the badge, punch type, adjusted time, and adjustment
     * type as text.
     *
     * @return the adjusted punch as a string
     */
    public String printAdjusted() {

        DateTimeFormatter dtf =
            DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");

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
     * Returns the original punch as text.
     *
     * @return the result of printOriginal()
     */
    @Override
    public String toString() {
        return printOriginal();
    }
    
    
    @Override
    public String toJson() {

    JsonObject json = toJsonObject();
    return Jsoner.serialize(json);

    }

    @Override
    public void toJson(Writer writable) throws IOException {

    JsonObject json = toJsonObject();
    json.toJson(writable);

    }

    private JsonObject toJsonObject() {

    JsonObject json = new JsonObject();

    DateTimeFormatter dateFormat =
            DateTimeFormatter.ofPattern(
                    "EEE MM/dd/yyyy HH:mm:ss",
                    java.util.Locale.US
            );

    json.put("id", id);
    json.put("terminalid", terminalid);

    json.put("badge",
            badge != null
                ? Jsoner.deserialize(
                        badge.toJson(),
                        new JsonObject()
                  )
                : null);

    json.put("eventtype",
            punchtype != null
                ? punchtype.toString()
                : null);

    json.put("originaltimestamp",
            originaltimestamp != null
                ? originaltimestamp.format(dateFormat)
                : null);

    json.put("adjustedtimestamp",
            adjustedtimestamp != null
                ? adjustedtimestamp.format(dateFormat)
                : null);

    json.put("adjustmenttype",
            adjustmenttype != null
                ? adjustmenttype.toString()
                : null);

    return json;

    }

}
