package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;

/**
 * Represents the rules for a single day's work schedule.
 */
public class DailySchedule implements Jsonable {

    private static final long MINUTES_PER_DAY = 24 * 60;

    private final Integer id;
    private final LocalTime shiftStart;
    private final LocalTime shiftStop;
    private final LocalTime lunchStart;
    private final LocalTime lunchStop;
    private final Integer roundInterval;
    private final Integer gracePeriod;
    private final Integer dockPenalty;
    private final Integer lunchThreshold;

    /**
     * Creates a DailySchedule from a map of parameters.
     *
     * @param params a map of schedule field names to their string values
     */
    public DailySchedule(Map<String, String> params) {
        this.id = Integer.valueOf(params.get("id"));
        this.shiftStart = LocalTime.parse(params.get("shiftstart"));
        this.shiftStop = LocalTime.parse(params.get("shiftstop"));
        this.lunchStart = LocalTime.parse(params.get("lunchstart"));
        this.lunchStop = LocalTime.parse(params.get("lunchstop"));
        this.roundInterval = Integer.valueOf(params.get("roundinterval"));
        this.gracePeriod = Integer.valueOf(params.get("graceperiod"));
        this.dockPenalty = Integer.valueOf(params.get("dockpenalty"));
        this.lunchThreshold = Integer.valueOf(params.get("lunchthreshold"));
    }

    /**
     * Returns the minutes from start to stop, wrapping past
     * midnight if stop is earlier than start.
     */
    private static long minutesBetween(LocalTime start, LocalTime stop) {
        long minutes = ChronoUnit.MINUTES.between(start, stop);
        if (minutes < 0) {
            minutes += MINUTES_PER_DAY;
        }
        return minutes;
    }

    public Integer getId() {
        return id;
    }

    public LocalTime getShiftStart() {
        return shiftStart;
    }

    public LocalTime getShiftStop() {
        return shiftStop;
    }

    public LocalTime getLunchStart() {
        return lunchStart;
    }

    public LocalTime getLunchStop() {
        return lunchStop;
    }

    public Integer getRoundInterval() {
        return roundInterval;
    }

    public Integer getGracePeriod() {
        return gracePeriod;
    }

    public Integer getDockPenalty() {
        return dockPenalty;
    }

    public Integer getLunchThreshold() {
        return lunchThreshold;
    }

    public long getShiftDuration() {
        return minutesBetween(shiftStart, shiftStop);
    }

    public long getLunchDuration() {
        return minutesBetween(lunchStart, lunchStop);
    }

    // Version 2: JSON Serialization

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

        DateTimeFormatter timeFormat =
                DateTimeFormatter.ofPattern("HH:mm:ss");

        json.put("shiftstart", shiftStart.format(timeFormat));
        json.put("shiftstop", shiftStop.format(timeFormat));
        json.put("lunchstart", lunchStart.format(timeFormat));
        json.put("lunchstop", lunchStop.format(timeFormat));

        json.put("graceperiod", gracePeriod);
        json.put("dockpenalty", dockPenalty);
        json.put("roundinterval", roundInterval);
        json.put("lunchthreshold", lunchThreshold);

        return json;

    }

}
