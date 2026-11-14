package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import com.github.cliftonlabs.json_simple.*;
import java.math.BigDecimal;
import org.junit.*;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.io.StringWriter;

public class Version2_JSONTest3 {
    
    private DAOFactory daoFactory;

    @Before
    public void setup() {

        daoFactory = new DAOFactory("tas.jdbc");

    }
    
    @Test
    public void testBadge1() {
        
        try {
        
            BadgeDAO badgeDao = daoFactory.getBadgeDAO();

            /* Expected JSON Data */

            String expectedJSON = "{\"id\":\"DF19620C\",\"description\":\"Forte, Genoveva G\"}";
            JsonObject expected = (JsonObject)(Jsoner.deserialize(expectedJSON));

            /* Get Badge */

            Badge b = badgeDao.find("DF19620C");

            /* JSON Conversion */

            String actualJSON = b.toJson();
            JsonObject actual = (JsonObject)(Jsoner.deserialize(actualJSON));

            /* Compare to Expected JSON */

            assertEquals(expected, actual);
            
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        
    }
    
    @Test
    public void testDepartment1() {
        
        JsonObject expected = Jsoner.deserialize("{\"id\": \"expected\"}", new JsonObject());
        JsonObject actual = Jsoner.deserialize("{\"id\": \"actual\"}", new JsonObject());
        
        try {
        
            DepartmentDAO departmentDao = daoFactory.getDepartmentDAO();

            /* Expected JSON Data */

            String expectedJSON = "{\"id\":3,\"description\":\"Warehouse\",\"terminalid\":106}";
            expected = (JsonObject)(Jsoner.deserialize(expectedJSON));

            /* Get Department */

            Department d = departmentDao.find(3);

            /* JSON Conversion */

            String actualJSON = d.toJson();
            actual = (JsonObject)(Jsoner.deserialize(actualJSON));
            
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        
        /* Compare to Expected JSON */

        assertEquals(expected, actual);
        
    }
    
    @Test
    public void testShift1() {
        
        JsonObject expected = Jsoner.deserialize("{\"id\": \"expected\"}", new JsonObject());
        JsonObject actual = Jsoner.deserialize("{\"id\": \"actual\"}", new JsonObject());
        
        try {
        
            ShiftDAO shiftDao = daoFactory.getShiftDAO();

            /* Expected JSON Data */

            String expectedJSON = "{\"id\":1,\"description\":\"Shift 1\",\"defaultschedule\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"schedule\":{\"1\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"2\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"3\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"4\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"5\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360}}}";
            expected = (JsonObject)(Jsoner.deserialize(expectedJSON));

            /* Get Shift */

            Shift s = shiftDao.find(1);

            /* JSON Conversion */

            String actualJSON = s.toJson();
            actual = (JsonObject)(Jsoner.deserialize(actualJSON));
            
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        
        /* Compare to Expected JSON */
        
        assertEquals(expected, actual);
        
    }
    
    @Test
    public void testEmployee1() {
        
        JsonObject expected = Jsoner.deserialize("{\"id\": \"expected\"}", new JsonObject());
        JsonObject actual = Jsoner.deserialize("{\"id\": \"actual\"}", new JsonObject());
        
        try {
        
            EmployeeDAO employeeDao = daoFactory.getEmployeeDAO();

            /* Expected JSON Data */

            String expectedJSON = "{\"id\":94,\"firstname\":\"Rose\",\"middlename\":\"R\",\"lastname\":\"Hill\",\"employeetype\":\"Temporary / Part-Time\",\"active\":\"01/08/2016\",\"inactive\":null,\"badge\":{\"description\":\"Hill, Rose R\",\"id\":\"C278A564\"},\"department\":{\"description\":\"Assembly\",\"id\":1,\"terminalid\":103},\"shift\":{\"schedule\":{\"1\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"},\"2\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"},\"3\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"},\"4\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"},\"5\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"}},\"description\":\"Shift 1\",\"id\":1,\"defaultschedule\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"}}}";
            expected = (JsonObject)(Jsoner.deserialize(expectedJSON));

            /* Get Employee */

            Employee e = employeeDao.find(94);

            /* JSON Conversion */

            String actualJSON = e.toJson();
            actual = (JsonObject)(Jsoner.deserialize(actualJSON));
            
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        
        /* Compare to Expected JSON */
        
        assertEquals(expected, actual);
        
    }
    
    @Test
    public void testAbsenteeism1() {
        
        JsonObject expected = Jsoner.deserialize("{\"id\": \"expected\"}", new JsonObject());
        JsonObject actual = Jsoner.deserialize("{\"id\": \"actual\"}", new JsonObject());
        
        try {
        
            EmployeeDAO employeeDAO = daoFactory.getEmployeeDAO();
            PunchDAO punchDAO = daoFactory.getPunchDAO();

            /* Expected JSON Data */

            String expectedJSON = "{\"payperiod\":\"09/02/2018\",\"percentage\":2.5000,\"employee\":{\"id\":16,\"firstname\":\"Matthew\",\"middlename\":\"S\",\"lastname\":\"Woods\",\"employeetype\":\"Full-Time\",\"active\":\"07/28/2015\",\"inactive\":null,\"badge\":{\"id\":\"28DC3FB8\",\"description\":\"Woods, Matthew S\"},\"department\":{\"id\":4,\"description\":\"Grinding\",\"terminalid\":104},\"shift\":{\"id\":1,\"description\":\"Shift 1\",\"defaultschedule\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"schedule\":{\"1\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"2\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"3\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"4\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"5\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360}}}}}";
            expected = (JsonObject)(Jsoner.deserialize(expectedJSON));

            /* Get Punch/Employee Objects */

            Punch p = punchDAO.find(3634);
            Employee e = employeeDAO.find(p.getBadge());
            Shift s = e.getShift();
            Badge b = e.getBadge();

            /* Get Pay Period Punch List */

            LocalDate ts = p.getOriginaltimestamp().toLocalDate();
            LocalDate begin = ts.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
            LocalDate end = begin.with(TemporalAdjusters.next(DayOfWeek.SATURDAY));

            ArrayList<Punch> punchlist = punchDAO.list(b, begin, end);

            /* Adjust Punch List */

            for (Punch punch : punchlist) {
                punch.adjust(s);
            }

            /* Compute Total Absenteeism for Pay Period */

            BigDecimal percentage = DAOUtility.calculateAbsenteeism(punchlist, s);

            /* Create/Serialize Absenteeism Object */

            Absenteeism a = new Absenteeism(e, ts, percentage);

            String actualJSON = a.toJson();
            actual = (JsonObject)(Jsoner.deserialize(actualJSON));
        
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        
        /* Compare to Expected JSON */

        assertEquals(expected, actual);
        
    }
    
    @Test
    public void testPunch1() {
        
        JsonArray expected = new JsonArray();
        JsonObject j1 = null, j2 = null, j3 = null, j4 = null;
        
        try {

            PunchDAO punchDAO = daoFactory.getPunchDAO();
            ShiftDAO shiftDAO = daoFactory.getShiftDAO();
            
            /* Expected JSON Data */

            String expectedJSON = "[{\"id\":3634,\"terminalid\":104,\"eventtype\":\"CLOCK IN\",\"badge\":{\"description\":\"Woods, Matthew S\",\"id\":\"28DC3FB8\"},\"originaltimestamp\":\"Fri 09/07/2018 06:50:35\",\"adjustedtimestamp\":\"Fri 09/07/2018 07:00:00\",\"adjustmenttype\":\"Shift Start\"},{\"id\":3687,\"terminalid\":104,\"eventtype\":\"CLOCK OUT\",\"badge\":{\"description\":\"Woods, Matthew S\",\"id\":\"28DC3FB8\"},\"originaltimestamp\":\"Fri 09/07/2018 12:03:54\",\"adjustedtimestamp\":\"Fri 09/07/2018 12:00:00\",\"adjustmenttype\":\"Lunch Start\"},{\"id\":3688,\"terminalid\":104,\"eventtype\":\"CLOCK IN\",\"badge\":{\"description\":\"Woods, Matthew S\",\"id\":\"28DC3FB8\"},\"originaltimestamp\":\"Fri 09/07/2018 12:23:41\",\"adjustedtimestamp\":\"Fri 09/07/2018 12:30:00\",\"adjustmenttype\":\"Lunch Stop\"},{\"id\":3716,\"terminalid\":104,\"eventtype\":\"CLOCK OUT\",\"badge\":{\"description\":\"Woods, Matthew S\",\"id\":\"28DC3FB8\"},\"originaltimestamp\":\"Fri 09/07/2018 15:34:13\",\"adjustedtimestamp\":\"Fri 09/07/2018 15:30:00\",\"adjustmenttype\":\"Shift Stop\"}]";
            expected = (JsonArray)(Jsoner.deserialize(expectedJSON));
            
            /* Get Shoft/Punch Objects */

            Shift s1 = shiftDAO.find(1);

            Punch p1 = punchDAO.find(3634);
            Punch p2 = punchDAO.find(3687);
            Punch p3 = punchDAO.find(3688);
            Punch p4 = punchDAO.find(3716);

            /* Adjust Punches According to Shift Ruleset */

            p1.adjust(s1);
            p2.adjust(s1);
            p3.adjust(s1);
            p4.adjust(s1);

            /* Serialize Punches */
            
            j1 = Jsoner.deserialize(p1.toJson(), new JsonObject());
            j2 = Jsoner.deserialize(p2.toJson(), new JsonObject());
            j3 = Jsoner.deserialize(p3.toJson(), new JsonObject());
            j4 = Jsoner.deserialize(p4.toJson(), new JsonObject());
            
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        
        assertEquals(expected.get(0), j1);
        assertEquals(expected.get(1), j2);
        assertEquals(expected.get(2), j3);
        assertEquals(expected.get(3), j4);

    }
    
    
/**
 * Test 7: Verify Badge JSON serialization
 * with special characters.
 */
    
    @Test
    public void testBadgeSpecialCharacters() throws Exception {

    Badge badge = new Badge(
            "ABC12345",
            "Smith, John \"Johnny\""
    );

    JsonObject json = (JsonObject) Jsoner.deserialize(
            badge.toJson()
    );

    assertEquals("ABC12345", json.get("id"));

    assertEquals(
            "Smith, John \"Johnny\"",
            json.get("description")
    );

    assertEquals(2, json.size());
}

/**
 * Test 8: Verify Employee JSON serialization
 * with nested Badge, Department, and Shift objects.
 */
    @Test
    public void testEmployeeNestedObjects() throws Exception {

    Badge badge = new Badge("TEST1234", "Test Employee");

    Department department = new Department(
            5, "Testing", 105
    );

    Map<String, String> params = new HashMap<>();

    params.put("id", "1");
    params.put("description", "Test Shift");
    params.put("dailyscheduleid", "1");
    params.put("shiftstart", "07:00:00");
    params.put("shiftstop", "15:30:00");
    params.put("lunchstart", "12:00:00");
    params.put("lunchstop", "12:30:00");
    params.put("roundinterval", "15");
    params.put("graceperiod", "5");
    params.put("dockpenalty", "15");
    params.put("lunchthreshold", "360");

    Shift shift = new Shift(params);

    Employee employee = new Employee(
            200,
            badge,
            "John",
            "A",
            "Smith",
            EmployeeType.FULL_TIME,
            department,
            java.sql.Timestamp.valueOf(
                    "2020-01-15 00:00:00"
            ),
            shift
    );

    JsonObject json = (JsonObject) Jsoner.deserialize(
            employee.toJson()
    );

    JsonObject badgeJson =
            (JsonObject) json.get("badge");

    JsonObject departmentJson =
            (JsonObject) json.get("department");

    JsonObject shiftJson =
            (JsonObject) json.get("shift");

    assertEquals("TEST1234", badgeJson.get("id"));

    assertEquals(
            "Testing",
            departmentJson.get("description")
    );

    assertEquals(
            "Test Shift",
            shiftJson.get("description")
    );

    assertEquals("01/15/2020", json.get("active"));

    assertEquals(
            "Full-Time",
            json.get("employeetype")
    );

    JsonObject schedules =
            (JsonObject) shiftJson.get("schedule");

    assertEquals(5, schedules.size());
}

/**
 * Test 9: Verify Punch JSON serialization
 * using StringWriter and null adjustment values.
 */
    @Test
    public void testPunchWriterSerialization() throws Exception {

    Badge badge = new Badge(
            "PUNCH123",
            "Test Punch Employee"
    );

    Punch punch = new Punch(
            100,
            105,
            badge,
            LocalDateTime.of(2020, 1, 15, 7, 0, 0),
            EventType.CLOCK_IN
    );

    StringWriter writer = new StringWriter();

    punch.toJson(writer);

    JsonObject json = (JsonObject) Jsoner.deserialize(
            writer.toString()
    );

    assertEquals(
            "CLOCK IN",
            json.get("eventtype")
    );

    assertEquals(
            "Wed 01/15/2020 07:00:00",
            json.get("originaltimestamp")
    );

    assertNull(json.get("adjustedtimestamp"));
    assertNull(json.get("adjustmenttype"));

    JsonObject badgeJson =
            (JsonObject) json.get("badge");

    assertEquals("PUNCH123", badgeJson.get("id"));
    
    }

}
