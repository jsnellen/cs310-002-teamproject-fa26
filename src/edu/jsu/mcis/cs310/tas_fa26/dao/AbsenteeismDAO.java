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

public class AbsenteeismDAO {

    private final DAOFactory daoFactory;

    public AbsenteeismDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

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