
package edu.jsu.mcis.cs310.tas_fa26.dao;

import com.github.cliftonlabs.json_simple.JsonArray;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.EmployeeType;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;

public final class ReportDAO {

    private final DAOFactory daoFactory;

    public ReportDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    public String getBadgeSummary(Integer departmentId) {

        JsonArray report = new JsonArray();

        String query =
                "SELECT e.badgeid, b.description AS name, "
                + "d.description AS department, e.employeetypeid "
                + "FROM employee e "
                + "JOIN badge b ON e.badgeid = b.id "
                + "JOIN department d ON e.departmentid = d.id "
                + "WHERE e.active IS NOT NULL ";

        if (departmentId != null) {
            query += "AND e.departmentid = ? ";
        }

        query += "ORDER BY b.description";

        Connection conn = daoFactory.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(query)) {

            if (departmentId != null) {
                ps.setInt(1, departmentId);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    JsonObject employee = new JsonObject();

                    employee.put("badgeid",
                            rs.getString("badgeid"));

                    employee.put("name",
                            rs.getString("name"));

                    employee.put("department",
                            rs.getString("department"));

                    int employeeTypeId =
                            rs.getInt("employeetypeid");

                    if (employeeTypeId == 1) {
                        employee.put("type",
                                "Full-Time Employee");
                    } else {
                        employee.put("type",
                                "Temporary Employee");
                    }

                    report.add(employee);
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return Jsoner.serialize(report);
    }

    public String getEmployeeSummary(Integer departmentId) {

        JsonArray report = new JsonArray();

        String query =
                "SELECT e.firstname, e.middlename, e.lastname, "
                + "e.badgeid, e.active, "
                + "d.description AS department, "
                + "t.description AS employeetype, "
                + "s.description AS shift "
                + "FROM employee e "
                + "JOIN department d ON e.departmentid = d.id "
                + "JOIN employeetype t ON e.employeetypeid = t.id "
                + "JOIN shift s ON e.shiftid = s.id "
                + "WHERE e.active IS NOT NULL ";

        if (departmentId != null) {
            query += "AND e.departmentid = ? ";
        }

        query += "ORDER BY d.description, e.firstname, "
                + "e.lastname, e.middlename";

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MM/dd/yyyy");

        Connection conn = daoFactory.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(query)) {

            if (departmentId != null) {
                ps.setInt(1, departmentId);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    JsonObject employee = new JsonObject();

                    employee.put("firstname",
                            rs.getString("firstname"));

                    employee.put("middlename",
                            rs.getString("middlename"));

                    employee.put("lastname",
                            rs.getString("lastname"));

                    employee.put("badgeid",
                            rs.getString("badgeid"));

                    Timestamp active =
                            rs.getTimestamp("active");

                    String startDate = active == null
                            ? null
                            : active.toLocalDateTime()
                                    .toLocalDate()
                                    .format(formatter);

                    employee.put("active", startDate);

                    employee.put("department",
                            rs.getString("department"));

                    employee.put("employeetype",
                            rs.getString("employeetype"));

                    employee.put("shift",
                            rs.getString("shift"));

                    report.add(employee);
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return Jsoner.serialize(report);
    }

    /**
     * Returns the Hours Summary report: every employee who worked during
     * the pay period containing the given date, with their total regular
     * and overtime hours. Regular hours are capped at 40 per pay period;
     * anything above that is overtime. Employees with no regular hours
     * are left out. Results are sorted by last, first, then middle name.
     *
     * @param date any date in the desired pay period
     * @param departmentId the department to include, or null for all
     * @param employeeType the employee type to include, or null for all
     * @return the report as a JSON array string
     * @throws DAOException if a database error occurs
     */
    public String getHoursSummary(LocalDate date, Integer departmentId,
            EmployeeType employeeType) {

        final int REGULAR_LIMIT = 40 * 60;

        JsonArray report = new JsonArray();

        LocalDate begin = date.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        LocalDate end = begin.plusDays(6);

        String query =
                "SELECT e.badgeid, e.firstname, e.middlename, e.lastname, "
                + "d.description AS department, "
                + "t.description AS employeetype, "
                + "s.description AS shift "
                + "FROM employee e "
                + "JOIN department d ON e.departmentid = d.id "
                + "JOIN employeetype t ON e.employeetypeid = t.id "
                + "JOIN shift s ON e.shiftid = s.id "
                + "WHERE 1 = 1 ";

        if (departmentId != null) {
            query += "AND e.departmentid = ? ";
        }
        if (employeeType != null) {
            query += "AND e.employeetypeid = ? ";
        }

        query += "ORDER BY e.lastname, e.firstname, e.middlename";

        // Read all matching employees first, then total their hours.
        ArrayList<HashMap<String, String>> employees = new ArrayList<>();

        Connection conn = daoFactory.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(query)) {

            int index = 1;

            if (departmentId != null) {
                ps.setInt(index++, departmentId);
            }
            if (employeeType != null) {
                ps.setInt(index++, employeeType.ordinal());
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    HashMap<String, String> row = new HashMap<>();
                    for (String column : new String[]{"badgeid",
                            "firstname", "middlename", "lastname",
                            "department", "employeetype", "shift"}) {
                        row.put(column, rs.getString(column));
                    }
                    employees.add(row);
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        PunchDAO punchDAO = daoFactory.getPunchDAO();
        ShiftDAO shiftDAO = daoFactory.getShiftDAO();

        for (HashMap<String, String> row : employees) {

            Badge badge = badgeDAO.find(row.get("badgeid"));
            if (badge == null) {
                continue;
            }

            ArrayList<Punch> punches = punchDAO.list(badge, begin, end);
            if (punches.isEmpty()) {
                continue;
            }

            // Use the shift with any overrides for this pay period.
            Shift shift = shiftDAO.find(badge, date);
            if (shift == null) {
                continue;
            }

            for (Punch punch : punches) {
                punch.adjust(shift);
            }

            int totalMinutes =
                    DAOUtility.calculateTotalMinutes(punches, shift);

            int regularMinutes = Math.min(totalMinutes, REGULAR_LIMIT);
            int overtimeMinutes = Math.max(totalMinutes - REGULAR_LIMIT, 0);

            if (regularMinutes <= 0) {
                continue;
            }

            JsonObject employee = new JsonObject();

            employee.put("name", row.get("lastname") + ", "
                    + row.get("firstname") + " " + row.get("middlename"));
            employee.put("lastname", row.get("lastname"));
            employee.put("middlename", row.get("middlename"));
            employee.put("department", row.get("department"));
            employee.put("employeetype", row.get("employeetype"));
            employee.put("shift", row.get("shift"));
            employee.put("regular", toHours(regularMinutes));
            employee.put("overtime", toHours(overtimeMinutes));

            report.add(employee);
        }

        return Jsoner.serialize(report);
    }

    /**
     * Converts minutes to hours, formatted to two decimal places.
     *
     * @param minutes the number of minutes
     * @return the hours as a string, such as "37.75"
     */
    private static String toHours(int minutes) {
        return BigDecimal.valueOf(minutes)
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP)
                .toPlainString();
    }

}
