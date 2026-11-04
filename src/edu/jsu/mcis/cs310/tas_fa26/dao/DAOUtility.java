package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.time.*;
import java.util.*;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import com.github.cliftonlabs.json_simple.*;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import edu.jsu.mcis.cs310.tas_fa26.EventType;


/**
 * 
 * Utility class for DAOs.  This is a final, non-constructable class containing
 * common DAO logic and other repeated and/or standardized code, refactored into
 * individual static methods.
 * 
 */
public final class DAOUtility {
    private DAOUtility() {
    }

    public static int calculateTotalMinutes(
            ArrayList<Punch> dailypunchlist, Shift shift) {

        int totalMinutes = 0;
        Punch clockIn = null;
        boolean lunchTaken = false;

        for (Punch punch : dailypunchlist) {

            if (punch.getPunchtype() == EventType.CLOCK_IN) {

                if (clockIn == null && totalMinutes > 0) {
                    lunchTaken = true;
                }

                clockIn = punch;

            } else if (punch.getPunchtype() == EventType.CLOCK_OUT) {

                if (clockIn != null) {

                    LocalDateTime start =
                            clockIn.getAdjustedtimestamp();

                    LocalDateTime stop =
                            punch.getAdjustedtimestamp();

                    long minutes =
                            ChronoUnit.MINUTES.between(start, stop);

                    if (minutes > 0) {
                        totalMinutes += (int) minutes;
                    }

                    clockIn = null;
                }

            } else if (punch.getPunchtype() == EventType.TIME_OUT) {

                // Exclude clock-in/time-out pairs.
                clockIn = null;

            }

        }

        /*
         * Deduct lunch only when the employee
         * worked more than the lunch threshold
         * without clocking out for lunch.
         */
        if (!lunchTaken &&
                totalMinutes > shift.getLunchThreshold()) {

            totalMinutes -= (int) shift.getLunchDuration();

        }

        return Math.max(totalMinutes, 0);
    }


    
    public static String getPunchListAsJSON(ArrayList<Punch> dailypunchlist){
        ArrayList<HashMap<String, String>> jsonData = new ArrayList<>();
     
    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");
     
    for (Punch punch : dailypunchlist){
     
        HashMap<String, String> punchData = new HashMap<>();
        punchData.put("id", String.valueOf(punch.getId()));
        punchData.put("badgeid", String.valueOf(punch.getBadge().getId()));
        punchData.put("terminalid", String.valueOf(punch.getTerminalid()));
        punchData.put("punchtype", String.valueOf(punch.getPunchtype()));
        punchData.put("adjustmenttype", String.valueOf(punch.getAdjustmenttype()));
        punchData.put("originaltimestamp", dtf.format(punch.getOriginaltimestamp()).toUpperCase());
        punchData.put("adjustedtimestamp", dtf.format(punch.getAdjustedtimestamp()).toUpperCase());
        jsonData.add(punchData);
     }
     
     String json = Jsoner.serialize(jsonData);
     
     return json;
     
     }

}