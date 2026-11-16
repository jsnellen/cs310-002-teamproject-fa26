
package edu.jsu.mcis.cs310.tas_fa26.dao;

import com.github.cliftonlabs.json_simple.JsonArray;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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

                    employee.put("badgeid", rs.getString("badgeid"));
                    employee.put("name", rs.getString("name"));
                    employee.put("department", rs.getString("department"));

                    int employeeTypeId = rs.getInt("employeetypeid");

                    if (employeeTypeId == 1) {
                        employee.put("type", "Full-Time Employee");
                    } else {
                        employee.put("type", "Temporary Employee");
                    }

                    report.add(employee);
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return Jsoner.serialize(report);
    }
}
