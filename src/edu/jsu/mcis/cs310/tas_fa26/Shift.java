package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Map;

public class Shift {

    private final Integer id;
    private final String description;
    private final LocalTime shiftstart, shiftstop, lunchstart, lunchstop;
    private final Integer roundinterval, graceperiod, dockpenalty, lunchthreshold;
    private final long shiftduration, lunchduration;

    public Shift(Map<String, String> params) {

        this.id = Integer.valueOf(params.get("id"));
        this.description = params.get("description");

        this.shiftstart = LocalTime.parse(params.get("shiftstart"));
        this.shiftstop = LocalTime.parse(params.get("shiftstop"));
        this.lunchstart = LocalTime.parse(params.get("lunchstart"));
        this.lunchstop = LocalTime.parse(params.get("lunchstop"));

        this.roundinterval = Integer.valueOf(params.get("roundinterval"));
        this.graceperiod = Integer.valueOf(params.get("graceperiod"));
        this.dockpenalty = Integer.valueOf(params.get("dockpenalty"));
        this.lunchthreshold = Integer.valueOf(params.get("lunchthreshold"));

        this.shiftduration = minutesBetween(shiftstart, shiftstop);
        this.lunchduration = minutesBetween(lunchstart, lunchstop);

    }
    private static long minutesBetween(LocalTime start, LocalTime stop) {
        long minutes = ChronoUnit.MINUTES.between(start, stop);
        if (minutes < 0) {
            minutes += 24 * 60; // handles shifts that cross midnight
        }
        return minutes;
    }

    public Integer getId() { return id; }
    public String getDescription() { return description; }
    public LocalTime getShiftstart() { return shiftstart; }
    public LocalTime getShiftstop() { return shiftstop; }
    public LocalTime getLunchstart() { return lunchstart; }
    public LocalTime getLunchstop() { return lunchstop; }
    public Integer getRoundinterval() { return roundinterval; }
    public Integer getGraceperiod() { return graceperiod; }
    public Integer getDockpenalty() { return dockpenalty; }
    public Integer getLunchthreshold() { return lunchthreshold; }
    public long getShiftduration() { return shiftduration; }
    public long getLunchduration() { return lunchduration; }

    @Override
    public String toString() {

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        StringBuilder s = new StringBuilder();

        s.append(description).append(": ");
        s.append(shiftstart.format(fmt)).append(" - ").append(shiftstop.format(fmt));
        s.append(" (").append(shiftduration).append(" minutes); ");
        s.append("Lunch: ");
        s.append(lunchstart.format(fmt)).append(" - ").append(lunchstop.format(fmt));
        s.append(" (").append(lunchduration).append(" minutes)");

        return s.toString();

    }

}
