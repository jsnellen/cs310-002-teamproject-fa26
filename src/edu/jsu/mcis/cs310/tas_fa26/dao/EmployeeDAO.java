package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Department;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import edu.jsu.mcis.cs310.tas_fa26.EmployeeType;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;

/**
 * Data access object for reading, creating, updating, and deleting
 * employees in the database.
 */
public class EmployeeDAO {

    private static final String QUERY_FIND =
            "SELECT id, badgeid, firstname, middlename, lastname, "
            + "employeetypeid, departmentid, active, inactive "
            + "FROM employee WHERE id = ?";

    private static final String QUERY_FIND_BY_BADGE =
            "SELECT id, badgeid, firstname, middlename, lastname, "
            + "employeetypeid, departmentid, active, inactive "
            + "FROM employee WHERE badgeid = ?";

    private static final String QUERY_CREATE =
            "INSERT INTO employee "
            + "(badgeid, firstname, middlename, lastname, "
            + "employeetypeid, departmentid, shiftid, active, inactive) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String QUERY_UPDATE =
            "UPDATE employee SET badgeid = ?, firstname = ?, "
            + "middlename = ?, lastname = ?, employeetypeid = ?, "
            + "departmentid = ?, shiftid = ?, active = ?, inactive = ? "
            + "WHERE id = ?";

    private static final String QUERY_DELETE =
            "DELETE FROM employee WHERE id = ?";

    private final DAOFactory daoFactory;

    /**
     * Creates an EmployeeDAO that uses the factory's connection.
     *
     * @param daoFactory the factory that supplies the connection
     */
    public EmployeeDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    /**
     * Finds an employee by ID.
     *
     * @param id the employee ID
     * @return the employee, or null if no employee has that ID
     * @throws DAOException if a database error occurs
     */
    public Employee find(int id) {

        Employee employee = null;

        Connection conn = daoFactory.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(QUERY_FIND)) {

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

    /**
     * Finds the employee who holds the given badge.
     *
     * @param badge the employee's badge
     * @return the employee, or null if none is found
     * @throws DAOException if a database error occurs
     */
    public Employee find(Badge badge) {

        Employee employee = null;

        Connection conn = daoFactory.getConnection();

        try (PreparedStatement ps =
                conn.prepareStatement(QUERY_FIND_BY_BADGE)) {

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

    /**
     * Creates a new employee record.
     *
     * The employee's badge must already exist in the database.
     * The database assigns the new employee's ID.
     *
     * @param employee the employee to insert
     * @return the generated employee ID, or null if insertion fails
     */
    public Integer create(Employee employee) {

        Connection conn = daoFactory.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(
                QUERY_CREATE, Statement.RETURN_GENERATED_KEYS)) {

            setEmployeeParameters(ps, employee);

            if (ps.executeUpdate() == 1) {

                try (ResultSet keys = ps.getGeneratedKeys()) {

                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }

        } catch (SQLException e) {
            return null;
        }

        return null;
    }

    /**
     * Updates all stored employee fields except the employee ID.
     *
     * Changes to the badge's description must be saved separately
     * through BadgeDAO.
     *
     * @param employee the employee containing the updated values
     * @return true if exactly one employee record was updated
     * @throws DAOException if a database error occurs
     */
    public boolean update(Employee employee) {

        Connection conn = daoFactory.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(QUERY_UPDATE)) {

            setEmployeeParameters(ps, employee);
            ps.setInt(10, employee.getId());

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }
    }

    /**
     * Deletes an employee by ID.
     *
     * The employee's badge is not deleted by this method.
     *
     * @param id the employee ID
     * @return true if exactly one employee record was deleted
     * @throws DAOException if a database error occurs
     */
    public boolean delete(int id) {

        Connection conn = daoFactory.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(QUERY_DELETE)) {

            ps.setInt(1, id);

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }
    }

    /**
     * Sets the shared parameters for employee insertion and updates.
     *
     * @param ps the prepared statement
     * @param employee the employee containing the field values
     * @throws SQLException if a parameter cannot be set
     */
    private void setEmployeeParameters(
            PreparedStatement ps, Employee employee) throws SQLException {

        ps.setString(1, employee.getBadge().getId());
        ps.setString(2, employee.getFirstname());
        ps.setString(3, employee.getMiddlename());
        ps.setString(4, employee.getLastname());

        // Database employee type IDs: full-time = 1, part-time = 0.
        if (employee.getEmployeeType() == EmployeeType.FULL_TIME) {
            ps.setInt(5, 1);
        } else if (employee.getEmployeeType() == EmployeeType.PART_TIME) {
            ps.setInt(5, 0);
        } else {
            ps.setNull(5, Types.TINYINT);
        }

        if (employee.getDepartment() != null) {
            ps.setInt(6, employee.getDepartment().getId());
        } else {
            ps.setNull(6, Types.TINYINT);
        }

        if (employee.getShift() != null) {
            ps.setInt(7, employee.getShift().getId());
        } else {
            ps.setNull(7, Types.TINYINT);
        }

        ps.setTimestamp(8, employee.getActive());

        if (employee.getInactive() != null) {
            ps.setTimestamp(9, employee.getInactive());
        } else {
            ps.setNull(9, Types.TIMESTAMP);
        }
    }

    /**
     * Builds an Employee from the current row of a result set,
     * loading the related badge, department, and shift.
     *
     * @param rs the result set positioned on an employee row
     * @return the new Employee
     * @throws SQLException if a column cannot be read
     */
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
        boolean hasDepartment = !rs.wasNull();

        Badge badge = daoFactory.getBadgeDAO().find(badgeid);

        Department department = hasDepartment
                ? daoFactory.getDepartmentDAO().find(departmentId)
                : null;

        Employee employee = new Employee(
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

        Timestamp inactive = rs.getTimestamp("inactive");

        if (inactive != null) {
            employee.setInactive(inactive.toLocalDateTime());
        }

        return employee;
    }

}