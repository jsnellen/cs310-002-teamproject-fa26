package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Department;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import edu.jsu.mcis.cs310.tas_fa26.EmployeeType;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EmployeeDAO {

    private final DAOFactory daoFactory;

    public EmployeeDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    public Employee find(int id) {

        Employee employee = null;

        Connection conn = daoFactory.getConnection();

        String query = "SELECT id, badgeid, firstname, middlename, lastname, "
                + "employeetypeid, departmentid, active "
                + "FROM employee WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    employee = createEmployee(rs);
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return employee;
    }

    public Employee find(Badge badge) {

        Employee employee = null;

        Connection conn = daoFactory.getConnection();

        String query = "SELECT id, badgeid, firstname, middlename, lastname, "
                + "employeetypeid, departmentid, active "
                + "FROM employee WHERE badgeid = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, badge.getId());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    employee = createEmployee(rs);
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return employee;
    }

    private Employee createEmployee(ResultSet rs) throws SQLException {

        int id = rs.getInt("id");
        String badgeid = rs.getString("badgeid");
        String firstname = rs.getString("firstname");
        String middlename = rs.getString("middlename");
        String lastname = rs.getString("lastname");

        int employeeTypeId = rs.getInt("employeetypeid");
        EmployeeType employeeType;

        if (employeeTypeId == 1) {
            employeeType = EmployeeType.FULL_TIME;
        } else {
            employeeType = EmployeeType.PART_TIME;
        }

        int departmentId = rs.getInt("departmentid");

        Badge badge = daoFactory.getBadgeDAO().find(badgeid);
        Department department = daoFactory.getDepartmentDAO().find(departmentId);

        return new Employee(
                id,
                badge,
                firstname,
                middlename,
                lastname,
                employeeType,
                department,
                rs.getTimestamp("active"),
                daoFactory.getShiftDAO().find(badge)
        );
    }
}
