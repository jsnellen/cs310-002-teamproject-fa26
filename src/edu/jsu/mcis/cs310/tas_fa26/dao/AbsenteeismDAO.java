package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Absenteeism;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/**
 * Data access object for reading and saving absenteeism records.
 */
public class AbsenteeismDAO {

    private final DAOFactory daoFactory;

    /**
     * Creates an AbsenteeismDAO that uses the factory's connection.
     *
     * @param daoFactory the factory that supplies the connection
     */
    public AbsenteeismDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    /**
     * Finds an employee's absenteeism record for the pay period
     * containing the given date. Pay periods start on Sunday.
     *
     * @param employee the employee
     * @param date any date in the pay period
     * @return the record, or null if none exists
     * @throws DAOException if a database error occurs
     */
    public Absenteeism find(Employee employee, LocalDate date) {

        LocalDate payperiod = date.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));

        String query = "SELECT percentage FROM absenteeism "
                + "WHERE employeeid = ? AND payperiod = ?";

        Connection conn = daoFactory.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, employee.getId());
            ps.setDate(2, java.sql.Date.valueOf(payperiod));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Absenteeism(
                            employee,
                            payperiod,
                            rs.getBigDecimal("percentage")
                    );
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return null;
    }

    /**
     * Saves an absenteeism record. If one already exists for the
     * same employee and pay period, its percentage is updated.
     *
     * @param absenteeism the record to save
     * @throws DAOException if a database error occurs
     */
    public void create(Absenteeism absenteeism) {

        String query = "INSERT INTO absenteeism "
                + "(employeeid, payperiod, percentage) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE percentage = ?";

        Connection conn = daoFactory.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, absenteeism.getEmployee().getId());
            ps.setDate(2, java.sql.Date.valueOf(
                    absenteeism.getPayperiod()));
            ps.setBigDecimal(3, absenteeism.getPercentage());
            ps.setBigDecimal(4, absenteeism.getPercentage());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }
    }
}