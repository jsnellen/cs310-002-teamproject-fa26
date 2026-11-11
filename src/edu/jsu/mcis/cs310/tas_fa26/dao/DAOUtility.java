package edu.jsu.mcis.cs310.tas_fa26.dao;

import com.github.cliftonlabs.json_simple.Jsoner;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Utility methods for calculating worked minutes, absenteeism,
 * and exporting punches as JSON.
 */
public final class DAOUtility {

    private DAOUtility() {
    }

    public static int calculateTotalMinutes(
            ArrayList<Punch> punchlist, Shift shift) {

        // Keep the caller's list unchanged.
        ArrayList<Punch> ordered = new ArrayList<>(punchlist);
        ordered.sort(Comparator.comparing(Punch::getOriginaltimestamp));

        // Group completed work periods by the clock-in's original date.
        Map<LocalDate, ArrayList<LocalDateTime[]>> days = new TreeMap<>();
        Punch clockIn = null;

        for (Punch punch : ordered) {

            if (punch.getPunchtype() == EventType.CLOCK_IN) {
                clockIn = punch;
            }
            else if (punch.getPunchtype() == EventType.TIME_OUT) {

                // Discard the unfinished work period.
                clockIn = null;
            }
            else if (punch.getPunchtype() == EventType.CLOCK_OUT
                    && clockIn != null) {

                LocalDateTime start = clockIn.getAdjustedtimestamp();
                LocalDateTime stop = punch.getAdjustedtimestamp();

                if (start == null || stop == null) {
                    throw new IllegalArgumentException(
                            "Clock-in and clock-out punches must be adjusted.");
                }

                if (stop.isBefore(start)) {
                    throw new IllegalArgumentException(
                            "Clock-out cannot be before clock-in.");
                }

                LocalDate day =
                        clockIn.getOriginaltimestamp().toLocalDate();

                days.computeIfAbsent(day, key -> new ArrayList<>())
                        .add(new LocalDateTime[]{start, stop});

                clockIn = null;
            }
        }

        long total = 0;

        for (Map.Entry<LocalDate, ArrayList<LocalDateTime[]>> entry
                : days.entrySet()) {

            ArrayList<LocalDateTime[]> periods = entry.getValue();

            DayOfWeek day = entry.getKey().getDayOfWeek();
            boolean weekend = day == DayOfWeek.SATURDAY
                    || day == DayOfWeek.SUNDAY;

            long dailyMinutes = 0;

            for (LocalDateTime[] period : periods) {
                dailyMinutes += ChronoUnit.MINUTES.between(
                        period[0], period[1]);
            }

            if (!weekend
                    && dailyMinutes > shift.getLunchThreshold()
                    && !hasRecordedLunch(periods, shift)) {

                dailyMinutes -= shift.getLunchDuration();
            }

            total += dailyMinutes;
        }

        return Math.toIntExact(total);
    }

    private static boolean hasRecordedLunch(
            ArrayList<LocalDateTime[]> periods, Shift shift) {

        for (int i = 1; i < periods.size(); i++) {

            LocalDateTime previousOut = periods.get(i - 1)[1];
            LocalDateTime nextIn = periods.get(i)[0];

            LocalDateTime lunchStart =
                    previousOut.toLocalDate().atTime(shift.getLunchStart());

            LocalDateTime lunchStop =
                    previousOut.toLocalDate().atTime(shift.getLunchStop());

            if (lunchStop.isBefore(lunchStart)) {
                lunchStop = lunchStop.plusDays(1);
            }

            if (!previousOut.isAfter(lunchStart)
                    && !nextIn.isBefore(lunchStop)) {
                return true;
            }
        }

        return false;
    }

    public static BigDecimal calculateAbsenteeism(
            ArrayList<Punch> punchlist, Shift s) {

        long scheduledMinutes =
                (s.getShiftDuration() - s.getLunchDuration()) * 5;

        if (scheduledMinutes <= 0) {
            throw new IllegalArgumentException(
                    "Scheduled work minutes must be greater than zero.");
        }

        int workedMinutes = calculateTotalMinutes(punchlist, s);

        BigDecimal missedMinutes = BigDecimal.valueOf(scheduledMinutes)
                .subtract(BigDecimal.valueOf(workedMinutes));

        return missedMinutes.multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(scheduledMinutes),
                        2, RoundingMode.HALF_UP);
    }

    public static String getPunchListAsJSON(
            ArrayList<Punch> dailypunchlist) {

        return Jsoner.serialize(createPunchData(dailypunchlist));
    }

    /**
     * Encodes adjusted pay-period punches, total accrued minutes,
     * and absenteeism as JSON.
     *
     * @param punchlist the already adjusted punches for the pay period
     * @param shift the employee's assigned shift
     * @return JSON containing punchlist, totalminutes, and absenteeism
     */
    public static String getPunchListPlusTotalsAsJSON(
            ArrayList<Punch> punchlist, Shift shift) {

        HashMap<String, Object> json = new HashMap<>();

        json.put("punchlist", createPunchData(punchlist));

        // The supplied tests expect a JSON number for totalminutes.
        json.put("totalminutes",
                calculateTotalMinutes(punchlist, shift));

        String absenteeism = calculateAbsenteeism(punchlist, shift)
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString() + "%";

        json.put("absenteeism", absenteeism);

        return Jsoner.serialize(json);
    }

    /**
     * Copies punch properties into maps for JSON serialization.
     * Preserves the order of the supplied punch list.
     *
     * @param punchlist the already adjusted punches to encode
     * @return a list of maps containing string-valued punch properties
     */
    private static ArrayList<HashMap<String, String>> createPunchData(
            ArrayList<Punch> punchlist) {

        ArrayList<HashMap<String, String>> jsonData = new ArrayList<>();

        DateTimeFormatter dtf =
                DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");

        for (Punch punch : punchlist) {

            HashMap<String, String> punchData = new HashMap<>();

            punchData.put("id", String.valueOf(punch.getId()));
            punchData.put("badgeid",
                    String.valueOf(punch.getBadge().getId()));
            punchData.put("terminalid",
                    String.valueOf(punch.getTerminalid()));
            punchData.put("punchtype",
                    String.valueOf(punch.getPunchtype()));
            punchData.put("adjustmenttype",
                    String.valueOf(punch.getAdjustmenttype()));
            punchData.put("originaltimestamp",
                    dtf.format(punch.getOriginaltimestamp()).toUpperCase());
            punchData.put("adjustedtimestamp",
                    dtf.format(punch.getAdjustedtimestamp()).toUpperCase());

            jsonData.add(punchData);
        }

        return jsonData;
    }
}