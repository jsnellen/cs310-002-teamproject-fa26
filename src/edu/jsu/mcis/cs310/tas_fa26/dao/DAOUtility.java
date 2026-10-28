package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import com.github.cliftonlabs.json_simple.*;

/**
 * 
 * Utility class for DAOs.  This is a final, non-constructable class containing
 * common DAO logic and other repeated and/or standardized code, refactored into
 * individual static methods.
 * 
 */
public final class DAOUtility {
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

}