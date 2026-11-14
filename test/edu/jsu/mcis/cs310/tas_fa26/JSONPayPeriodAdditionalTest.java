package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOUtility;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;


/**
 * Additional pay-period JSON tests for different employees,
 * departments, and shift rules.
 *
 *
 */
public class JSONPayPeriodAdditionalTest {

    private DAOFactory daoFactory;

    @Before
    public void setup() {
        daoFactory = new DAOFactory("tas.jdbc");
    }

    @Test
    public void testEarlyLunchOfficePayPeriod() throws Exception {

        /*
         * Each row contains:
         * punch ID, original timestamp, adjusted timestamp,
         * punch type, adjustment type.
         */
        String[][] expectedPunches = {
            {"3313", "2018-09-04T06:59:35", "2018-09-04T07:00:00",
                "CLOCK IN", "Shift Start"},
            {"3329", "2018-09-04T11:34:01", "2018-09-04T11:30:00",
                "CLOCK OUT", "Lunch Start"},
            {"3330", "2018-09-04T11:50:27", "2018-09-04T12:00:00",
                "CLOCK IN", "Lunch Stop"},
            {"3350", "2018-09-04T16:57:03", "2018-09-04T17:00:00",
                "CLOCK OUT", "Interval Round"},
            {"3423", "2018-09-05T06:58:12", "2018-09-05T07:00:00",
                "CLOCK IN", "Shift Start"},
            {"3456", "2018-09-05T11:30:28", "2018-09-05T11:30:00",
                "CLOCK OUT", "Lunch Start"},
            {"3458", "2018-09-05T11:56:07", "2018-09-05T12:00:00",
                "CLOCK IN", "Lunch Stop"},
            {"3509", "2018-09-05T17:41:10", "2018-09-05T17:45:00",
                "CLOCK OUT", "Interval Round"}
        };

        /*
         * Tuesday: 270 + 300 = 570 minutes.
         * Wednesday: 270 + 345 = 615 minutes.
         * Recorded lunch gaps already exclude lunch.
         * Total: 1185 minutes.
         * Absenteeism: (2400 - 1185) / 2400 * 100 = 50.63%.
         */
        checkPayPeriod(
                "4382D92D", "Office", 3,
                1185, "50.63%", expectedPunches);
    }

    @Test
    public void testShift2AssemblyPayPeriod() throws Exception {

        String[][] expectedPunches = {
            {"3278", "2018-09-04T06:47:54", "2018-09-04T06:45:00",
                "CLOCK IN", "Interval Round"},
            {"3343", "2018-09-04T15:32:28", "2018-09-04T15:30:00",
                "CLOCK OUT", "Interval Round"},
            {"3401", "2018-09-05T06:51:46", "2018-09-05T06:45:00",
                "CLOCK IN", "Interval Round"},
            {"3515", "2018-09-05T19:31:33", "2018-09-05T19:30:00",
                "CLOCK OUT", "Interval Round"},
            {"3537", "2018-09-06T06:52:53", "2018-09-06T07:00:00",
                "CLOCK IN", "Interval Round"},
            {"3798", "2018-09-06T17:30:00", "2018-09-06T17:30:00",
                "CLOCK OUT", "None"},
            {"3799", "2018-09-07T07:15:00", "2018-09-07T07:15:00",
                "CLOCK IN", "None"},
            {"3801", "2018-09-07T15:30:00", "2018-09-07T15:30:00",
                "CLOCK OUT", "None"}
        };

        /*
         * Daily minutes after a 30-minute lunch deduction:
         * Tuesday: 525 - 30 = 495.
         * Wednesday: 765 - 30 = 735.
         * Thursday: 630 - 30 = 600.
         * Friday: 495 - 30 = 465.
         * Total: 2295 minutes.
         * Absenteeism: (2400 - 2295) / 2400 * 100 = 4.38%.
         */
        checkPayPeriod(
                "76E920D9", "Assembly", 2,
                2295, "4.38%", expectedPunches);
    }

    private void checkPayPeriod(
            String badgeId,
            String department,
            int shiftId,
            int expectedMinutes,
            String expectedAbsenteeism,
            String[][] expectedPunches) throws Exception {

        Badge badge = daoFactory.getBadgeDAO().find(badgeId);
        assertNotNull("Badge must exist", badge);

        Employee employee = daoFactory.getEmployeeDAO().find(badge);
        assertNotNull("Employee must exist", employee);
        assertEquals(department,
                employee.getDepartment().getDescription());

        Shift shift = employee.getShift();
        assertNotNull("Assigned shift must exist", shift);
        assertEquals(Integer.valueOf(shiftId), shift.getId());

        // Verify the rules used to calculate the expected values.
        assertEquals(Integer.valueOf(15), shift.getRoundInterval());
        assertEquals(30L, shift.getLunchDuration());
        assertEquals(510L, shift.getShiftDuration());

        ArrayList<Punch> punches = daoFactory.getPunchDAO().list(
                badge,
                LocalDate.of(2018, 9, 2),
                LocalDate.of(2018, 9, 8));

        assertEquals("Unexpected number of punches",
                expectedPunches.length, punches.size());

        for (Punch punch : punches) {
            punch.adjust(shift);
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                "EEE MM/dd/yyyy HH:mm:ss", Locale.ENGLISH);

        ArrayList<HashMap<String, String>> expectedList =
                new ArrayList<>();

        for (int i = 0; i < expectedPunches.length; i++) {

            String[] row = expectedPunches[i];
            Punch punch = punches.get(i);

            assertEquals("Unexpected punch order",
                    Integer.valueOf(row[0]), punch.getId());

            HashMap<String, String> expectedPunch = new HashMap<>();

            expectedPunch.put("id", row[0]);
            expectedPunch.put("badgeid", badgeId);

            // Check that serialization preserves the source terminal ID.
            expectedPunch.put("terminalid",
                    String.valueOf(punch.getTerminalid()));

            expectedPunch.put("originaltimestamp",
                    formatter.format(LocalDateTime.parse(row[1]))
                            .toUpperCase(Locale.ENGLISH));

            expectedPunch.put("adjustedtimestamp",
                    formatter.format(LocalDateTime.parse(row[2]))
                            .toUpperCase(Locale.ENGLISH));

            expectedPunch.put("punchtype", row[3]);
            expectedPunch.put("adjustmenttype", row[4]);

            expectedList.add(expectedPunch);
        }

        HashMap<String, Object> expectedData = new HashMap<>();
        expectedData.put("punchlist", expectedList);
        expectedData.put("totalminutes", expectedMinutes);
        expectedData.put("absenteeism", expectedAbsenteeism);

        JsonObject expected = (JsonObject) Jsoner.deserialize(
                Jsoner.serialize(expectedData));

        JsonObject actual = (JsonObject) Jsoner.deserialize(
                DAOUtility.getPunchListPlusTotalsAsJSON(punches, shift));

        assertEquals(expected, actual);
    }
}