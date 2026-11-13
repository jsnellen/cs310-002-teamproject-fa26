package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

/**
 * Represents the rules for a single day's work schedule.
 */
public class DailySchedule {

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
}
