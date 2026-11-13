
package edu.jsu.mcis.cs310.tas_fa26.dao;

import com.github.cliftonlabs.json_simple.Jsoner;
import edu.jsu.mcis.cs310.tas_fa26.DailySchedule;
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

    /**
     * Calculates the total minutes worked from a list of punches.
     * Each clock-in is paired with the next clock-out; a time-out
     * discards the open pair. On weekdays, the day's lunch duration
     * is deducted when the daily total passes the lunch threshold
     * and no lunch break was punched.
     *
     * @param punchlist the punches to total, in any order
     * @param shift the shift whose daily schedules set the lunch rules
     * @return the total minutes worked
     * @throws IllegalArgumentException if a paired punch is not
     *         adjusted or a clock-out comes before its clock-in
     */
    public static int calculateTotalMinutes(
            ArrayList<Punch> punchlist, Shift shift) {

        ArrayList<Punch> ordered = new ArrayList<>(punchlist);

        ordered.sort(
                Comparator.comparing(Punch::getOriginaltimestamp)
        );

        Map<LocalDate, ArrayList<LocalDateTime[]>> days =
                new TreeMap<>();

        Punch clockIn = null;

        for (Punch punch : ordered) {

            if (punch.getPunchtype() == EventType.CLOCK_IN) {

                clockIn = punch;

            } else if (punch.getPunchtype() == EventType.TIME_OUT) {

                clockIn = null;

            } else if (punch.getPunchtype() == EventType.CLOCK_OUT
                    && clockIn != null) {

                LocalDateTime start =
                        clockIn.getAdjustedtimestamp();

                LocalDateTime stop =
                        punch.getAdjustedtimestamp();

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

                days.computeIfAbsent(
                        day, key -> new ArrayList<>()
                ).add(new LocalDateTime[]{start, stop});

                clockIn = null;
            }
        }

        long total = 0;

        for (Map.Entry<LocalDate, ArrayList<LocalDateTime[]>> entry
                : days.entrySet()) {

            ArrayList<LocalDateTime[]> periods = entry.getValue();

            DayOfWeek day = entry.getKey().getDayOfWeek();

            DailySchedule schedule =
                    shift.getDailySchedule(day);

            boolean weekend =
                    day == DayOfWeek.SATURDAY
                    || day == DayOfWeek.SUNDAY;

            long dailyMinutes = 0;

            for (LocalDateTime[] period : periods) {

                dailyMinutes += ChronoUnit.MINUTES.between(
                        period[0], period[1]
                );
            }

            if (!weekend
                    && schedule.getShiftDuration() > 0
                    && dailyMinutes > schedule.getLunchThreshold()
                    && !hasRecordedLunch(periods, schedule)) {

                dailyMinutes -= schedule.getLunchDuration();
            }

            total += dailyMinutes;
        }

        return Math.toIntExact(total);
    }

    /**
     * Checks whether the work periods include a break that covers
     * the schedule's lunch period.
     *
     * @param periods the start and stop times of each work period
     * @param schedule the daily schedule that defines the lunch period
     * @return true if a lunch break was punched
     */
    private static boolean hasRecordedLunch(
            ArrayList<LocalDateTime[]> periods,
            DailySchedule schedule) {

        for (int i = 1; i < periods.size(); i++) {

            LocalDateTime previousOut =
                    periods.get(i - 1)[1];

            LocalDateTime nextIn =
                    periods.get(i)[0];

            LocalDateTime lunchStart =
                    previousOut.toLocalDate().atTime(
                            schedule.getLunchStart()
                    );

            LocalDateTime lunchStop =
                    previousOut.toLocalDate().atTime(
                            schedule.getLunchStop()
                    );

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

    /**
     * Calculates the absenteeism percentage for a pay period:
     * the share of scheduled minutes that were not worked.
     * Scheduled minutes are the Monday-Friday shift minutes,
     * minus lunch, from each day's schedule.
     *
     * @param punchlist the punches for the pay period
     * @param shift the employee's shift
     * @return the percentage, rounded to two decimal places
     * @throws IllegalArgumentException if scheduled minutes are
     *         zero or less
     */
    public static BigDecimal calculateAbsenteeism(
            ArrayList<Punch> punchlist, Shift shift) {

        long scheduledMinutes = 0;

        for (int day = 1; day <= 5; day++) {

            DayOfWeek dayOfWeek = DayOfWeek.of(day);

            DailySchedule schedule =
                    shift.getDailySchedule(dayOfWeek);

            long shiftMinutes =
                    schedule.getShiftDuration();

            long lunchMinutes =
                    schedule.getLunchDuration();

            if (shiftMinutes > 0) {
                scheduledMinutes +=
                        shiftMinutes - lunchMinutes;
            }
        }

        if (scheduledMinutes <= 0) {
            throw new IllegalArgumentException(
                    "Scheduled work minutes must be greater than zero.");
        }

        int workedMinutes =
                calculateTotalMinutes(punchlist, shift);

        BigDecimal missedMinutes =
                BigDecimal.valueOf(scheduledMinutes)
                        .subtract(
                                BigDecimal.valueOf(workedMinutes)
                        );

        return missedMinutes
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        BigDecimal.valueOf(scheduledMinutes),
                        2,
                        RoundingMode.HALF_UP
                );
    }

    /**
     * Converts a list of punches into a JSON array string.
     *
     * @param dailypunchlist the punches to convert
     * @return the punches as JSON
     */
    public static String getPunchListAsJSON(
            ArrayList<Punch> dailypunchlist) {

        return Jsoner.serialize(
                createPunchData(dailypunchlist)
        );
    }

    /**
     * Converts a pay period's punches into a JSON object with the
     * punch list, total minutes worked, and absenteeism percentage.
     *
     * @param punchlist the punches for the pay period
     * @param shift the employee's shift
     * @return the punches and totals as JSON
     */
    public static String getPunchListPlusTotalsAsJSON(
            ArrayList<Punch> punchlist, Shift shift) {

        HashMap<String, Object> json = new HashMap<>();

        json.put(
                "punchlist",
                createPunchData(punchlist)
        );

        json.put(
                "totalminutes",
                calculateTotalMinutes(punchlist, shift)
        );

        String absenteeism =
                calculateAbsenteeism(punchlist, shift)
                        .setScale(2, RoundingMode.HALF_UP)
                        .toPlainString() + "%";

        json.put("absenteeism", absenteeism);

        return Jsoner.serialize(json);
    }

    /**
     * Builds a list of maps, one per punch, holding the punch
     * fields as strings for JSON output.
     *
     * @param punchlist the punches to convert
     * @return the punch data
     */
    private static ArrayList<HashMap<String, String>>
            createPunchData(ArrayList<Punch> punchlist) {

        ArrayList<HashMap<String, String>> jsonData =
                new ArrayList<>();

        DateTimeFormatter dtf =
                DateTimeFormatter.ofPattern(
                        "EEE MM/dd/yyyy HH:mm:ss"
                );

        for (Punch punch : punchlist) {

            HashMap<String, String> punchData =
                    new HashMap<>();

            punchData.put(
                    "id",
                    String.valueOf(punch.getId())
            );

            punchData.put(
                    "badgeid",
                    String.valueOf(
                            punch.getBadge().getId()
                    )
            );

            punchData.put(
                    "terminalid",
                    String.valueOf(
                            punch.getTerminalid()
                    )
            );

            punchData.put(
                    "punchtype",
                    String.valueOf(
                            punch.getPunchtype()
                    )
            );

            punchData.put(
                    "adjustmenttype",
                    String.valueOf(
                            punch.getAdjustmenttype()
                    )
            );

            punchData.put(
                    "originaltimestamp",
                    dtf.format(
                            punch.getOriginaltimestamp()
                    ).toUpperCase()
            );

            punchData.put(
                    "adjustedtimestamp",
                    dtf.format(
                            punch.getAdjustedtimestamp()
                    ).toUpperCase()
            );

            jsonData.add(punchData);
        }

        return jsonData;
    }
}
