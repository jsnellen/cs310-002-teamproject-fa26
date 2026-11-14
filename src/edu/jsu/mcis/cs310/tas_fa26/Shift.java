package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.time.DayOfWeek;
import java.util.EnumMap;

import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;

/**
 * Represents a work shift and its default daily schedule.
 */
public class Shift implements Jsonable {

    private final Integer id;
    private final String description;
    private final DailySchedule defaultSchedule;
    private final Map<DayOfWeek, DailySchedule> dailySchedules =
            new EnumMap<>(DayOfWeek.class);

    /**
     * Creates a Shift from a map of parameters.
     *
     * @param params a map of shift field names to their string values
     */
    public Shift(Map<String, String> params) {
        this.id = Integer.valueOf(params.get("id"));
        this.description = params.get("description");

        Map<String, String> scheduleParams =
                new java.util.HashMap<>(params);

        scheduleParams.put("id", params.get("dailyscheduleid"));

        this.defaultSchedule = new DailySchedule(scheduleParams);

        for (int day = 1; day <= 5; day++) {
            dailySchedules.put(DayOfWeek.of(day), defaultSchedule);
        }
    }

    public Integer getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public DailySchedule getDefaultSchedule() {
        return defaultSchedule;
    }

    /**
     * Sets the schedule for one day of the week,
     * replacing the default.
     */
    public void setDailySchedule(DayOfWeek day, DailySchedule schedule) {
        dailySchedules.put(day, schedule);
    }

    /**
     * Returns the schedule for a day of the week,
     * or the default schedule if that day has none.
     */
    public DailySchedule getDailySchedule(DayOfWeek day) {
        return dailySchedules.getOrDefault(day, defaultSchedule);
    }

    public LocalTime getShiftStart() {
        return defaultSchedule.getShiftStart();
    }

    public LocalTime getShiftStop() {
        return defaultSchedule.getShiftStop();
    }

    public LocalTime getLunchStart() {
        return defaultSchedule.getLunchStart();
    }

    public LocalTime getLunchStop() {
        return defaultSchedule.getLunchStop();
    }

    public Integer getRoundInterval() {
        return defaultSchedule.getRoundInterval();
    }

    public Integer getGracePeriod() {
        return defaultSchedule.getGracePeriod();
    }

    public Integer getDockPenalty() {
        return defaultSchedule.getDockPenalty();
    }

    public Integer getLunchThreshold() {
        return defaultSchedule.getLunchThreshold();
    }

    public long getShiftDuration() {
        return defaultSchedule.getShiftDuration();
    }

    public long getLunchDuration() {
        return defaultSchedule.getLunchDuration();
    }

    @Override
    public String toString() {

        DateTimeFormatter timeFormat =
                DateTimeFormatter.ofPattern("HH:mm");

        StringBuilder output = new StringBuilder();

        output.append(description).append(": ");
        output.append(getShiftStart().format(timeFormat)).append(" - ");
        output.append(getShiftStop().format(timeFormat));

        output.append(" (").append(getShiftDuration())
                .append(" minutes); ");

        output.append("Lunch: ");
        output.append(getLunchStart().format(timeFormat)).append(" - ");
        output.append(getLunchStop().format(timeFormat));

        output.append(" (").append(getLunchDuration())
                .append(" minutes)");

        return output.toString();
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

        json.put("id", id);
        json.put("description", description);

        // Serialize the default daily schedule
        JsonObject defaultJson =
                Jsoner.deserialize(
                        defaultSchedule.toJson(),
                        new JsonObject()
                );

        json.put("defaultschedule", defaultJson);

        // Serialize Monday through Friday schedules
        JsonObject scheduleJson = new JsonObject();

        for (int day = 1; day <= 5; day++) {

            DayOfWeek dayOfWeek = DayOfWeek.of(day);

            DailySchedule dailySchedule =
                    getDailySchedule(dayOfWeek);

            JsonObject dailyJson =
                    Jsoner.deserialize(
                            dailySchedule.toJson(),
                            new JsonObject()
                    );

            scheduleJson.put(String.valueOf(day), dailyJson);

        }

        json.put("schedule", scheduleJson);

        return json;

    }

}

