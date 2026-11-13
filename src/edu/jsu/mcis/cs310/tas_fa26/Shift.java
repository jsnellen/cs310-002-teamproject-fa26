package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.time.DayOfWeek;
import java.util.EnumMap;

/**
 * Represents a work shift and its default daily schedule.
 *
 * @author Bishek Shrestha
 */
public class Shift {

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
        Map<String, String> scheduleParams = new java.util.HashMap<>(params);
        scheduleParams.put("id", params.get("dailyscheduleid"));
        this.defaultSchedule = new DailySchedule(scheduleParams);
        for (int day = 1; day <= 5; day++) {
            dailySchedules.put(DayOfWeek.of(day), defaultSchedule);
         }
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
     * Returns the default daily schedule.
     *
     * @return the default daily schedule
     */
    public DailySchedule getDefaultSchedule() {
        return defaultSchedule;
    }
    
    public void setDailySchedule(DayOfWeek day, DailySchedule schedule) {
        dailySchedules.put(day, schedule);
    }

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
        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm");

        StringBuilder output = new StringBuilder();

        output.append(description).append(": ");
        output.append(getShiftStart().format(timeFormat)).append(" - ");
        output.append(getShiftStop().format(timeFormat));

        output.append(" (").append(getShiftDuration()).append(" minutes); ");

        output.append("Lunch: ");
        output.append(getLunchStart().format(timeFormat)).append(" - ");
        output.append(getLunchStop().format(timeFormat));

        output.append(" (").append(getLunchDuration()).append(" minutes)");

        return output.toString();
    }
}
