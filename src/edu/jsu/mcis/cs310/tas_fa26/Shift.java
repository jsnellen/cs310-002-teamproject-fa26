package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.time.DayOfWeek;
import java.util.EnumMap;

/**
 * Represents a work shift and its default daily schedule.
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
    
    /**
     * Sets the schedule for one day of the week, replacing the default.
     *
     * @param day the day of the week
     * @param schedule the schedule to use on that day
     */
    public void setDailySchedule(DayOfWeek day, DailySchedule schedule) {
        dailySchedules.put(day, schedule);
    }

    /**
     * Returns the schedule for a day of the week, or the default
     * schedule if that day has none.
     *
     * @param day the day of the week
     * @return the schedule for that day
     */
    public DailySchedule getDailySchedule(DayOfWeek day) {
        return dailySchedules.getOrDefault(day, defaultSchedule);
    }

    /**
     * Returns the default shift start time.
     *
     * @return the default shift start time
     */
    public LocalTime getShiftStart() {
        return defaultSchedule.getShiftStart();
    }

    /**
     * Returns the default shift stop time.
     *
     * @return the default shift stop time
     */
    public LocalTime getShiftStop() {
        return defaultSchedule.getShiftStop();
    }

    /**
     * Returns the default lunch start time.
     *
     * @return the default lunch start time
     */
    public LocalTime getLunchStart() {
        return defaultSchedule.getLunchStart();
    }

    /**
     * Returns the default lunch stop time.
     *
     * @return the default lunch stop time
     */
    public LocalTime getLunchStop() {
        return defaultSchedule.getLunchStop();
    }

    /**
     * Returns the default rounding interval in minutes.
     *
     * @return the default rounding interval in minutes
     */
    public Integer getRoundInterval() {
        return defaultSchedule.getRoundInterval();
    }

    /**
     * Returns the default grace period in minutes.
     *
     * @return the default grace period in minutes
     */
    public Integer getGracePeriod() {
        return defaultSchedule.getGracePeriod();
    }

    /**
     * Returns the default dock penalty in minutes.
     *
     * @return the default dock penalty in minutes
     */
    public Integer getDockPenalty() {
        return defaultSchedule.getDockPenalty();
    }

    /**
     * Returns the default minutes worked before lunch is deducted.
     *
     * @return the default minutes worked before lunch is deducted
     */
    public Integer getLunchThreshold() {
        return defaultSchedule.getLunchThreshold();
    }

    /**
     * Returns the default shift length in minutes.
     *
     * @return the default shift length in minutes
     */
    public long getShiftDuration() {
        return defaultSchedule.getShiftDuration();
    }

    /**
     * Returns the default lunch length in minutes.
     *
     * @return the default lunch length in minutes
     */
    public long getLunchDuration() {
        return defaultSchedule.getLunchDuration();
    }

    /**
     * Returns a summary of the default shift and lunch times.
     *
     * @return the shift as a string
     */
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
