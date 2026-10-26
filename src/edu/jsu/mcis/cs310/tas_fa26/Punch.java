package edu.jsu.mcis.cs310.tas_fa26;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Punch {
    
    private Integer id;
    private int terminalid;
    private Badge badge;
    private LocalDateTime originaltimestamp;
    private EventType punchtype;
    private LocalDateTime adjustedtimestamp;
    private PunchAdjustmentType adjustmenttype;

    public Punch(Integer id, int terminalid, Badge badge, LocalDateTime timestamp, EventType eventtype) {
        this.id = id;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = timestamp;
        this.punchtype = eventtype;
        this.adjustedtimestamp = null;
        this.adjustmenttype = null;
    }
    
    public Punch(int terminalid, Badge badge, EventType punchtype) {
        this.id = null;
        this.terminalid = terminalid;
        this.badge = badge;
        this.punchtype = punchtype;
        this.originaltimestamp = LocalDateTime.now().withNano(0);
        this.adjustedtimestamp = null;
        this.adjustmenttype = null;
    }

    public Integer getId() {
        return id;
    }

    public int getTerminalid() {
        return terminalid;
    }

    public Badge getBadge() {
        return badge;
    }

    public LocalDateTime getOriginaltimestamp() {
        return originaltimestamp;
    }

    public EventType getPunchtype() {
        return punchtype;
    }

    public LocalDateTime getAdjustedtimestamp() {
        return adjustedtimestamp;
    }

    public PunchAdjustmentType getAdjustmenttype() {
        return adjustmenttype;
    }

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
  

    private PunchAdjustmentType getIntervalAdjustmentType(LocalDateTime original, LocalDateTime adjusted, int interval) {

        LocalDateTime cleaned = original.withSecond(0).withNano(0);

        if (cleaned.equals(adjusted) && cleaned.getMinute() % interval == 0) {
            return PunchAdjustmentType.NONE;
        }

        return PunchAdjustmentType.INTERVAL_ROUND;
    }

    public String printOriginal() {
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");
        
        StringBuilder sb = new StringBuilder();
        
        sb.append('#');
        sb.append(badge.getId());
        sb.append(' ').append(punchtype);
        sb.append(": ").append(dtf.format(originaltimestamp));
        
        return sb.toString().toUpperCase().trim();
    }
    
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
    
    @Override
    public String toString() {
        return printOriginal();
    }
}