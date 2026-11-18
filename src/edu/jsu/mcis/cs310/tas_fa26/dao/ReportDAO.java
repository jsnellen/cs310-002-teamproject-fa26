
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
}
