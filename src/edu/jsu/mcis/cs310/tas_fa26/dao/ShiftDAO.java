
package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.DailySchedule;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.sql.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashMap;

/**
 * Data access object for reading shifts and their daily
 * schedules from the database.
 */
public class ShiftDAO {

    private static final String QUERY_FIND =
        "SELECT s.id, s.description, d.id AS dailyscheduleid, " +
        "d.shiftstart, d.shiftstop, d.roundinterval, " +
        "d.graceperiod, d.dockpenalty, d.lunchstart, " +
        "d.lunchstop, d.lunchthreshold " +
        "FROM shift s " +
        "JOIN dailyschedule d ON s.dailyscheduleid = d.id " +
        "WHERE s.id = ?";

    private static final String QUERY_FIND_BY_BADGE =
        "SELECT shiftid FROM employee WHERE badgeid = ?";

    private static final String QUERY_OVERRIDES =
        "SELECT so.id AS overrideid, so.day, " +
        "so.start AS overridestart, so.end AS overrideend, " +
        "d.id AS dailyscheduleid, " +
        "d.shiftstart, d.shiftstop, d.roundinterval, " +
        "d.graceperiod, d.dockpenalty, d.lunchstart, " +
        "d.lunchstop, d.lunchthreshold " +
        "FROM scheduleoverride so " +
        "JOIN dailyschedule d ON so.dailyscheduleid = d.id " +
        "WHERE so.start < ? " +
        "AND (so.end IS NULL OR so.end >= ?) " +
        "AND (so.badgeid IS NULL OR so.badgeid = ?) " +
        "ORDER BY " +
        "CASE WHEN so.end IS NULL THEN 0 ELSE 1 END, " +
        "CASE WHEN so.badgeid IS NULL THEN 0 ELSE 1 END, " +
        "so.start, so.id";

    private final DAOFactory daoFactory;

    /**
     * Creates a ShiftDAO that uses the factory's connection.
     *
     * @param daoFactory the factory that supplies the connection
     */
    public ShiftDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    /**
     * Copies the daily schedule columns from the current row
     * into a map.
     *
     * @param rs the result set positioned on a schedule row
     * @return the schedule fields as strings
     * @throws SQLException if a column cannot be read
     */
    private HashMap<String, String> getScheduleData(ResultSet rs)
            throws SQLException {

        HashMap<String, String> data = new HashMap<>();

        data.put("id", rs.getString("dailyscheduleid"));
        data.put("shiftstart", rs.getString("shiftstart"));
        data.put("shiftstop", rs.getString("shiftstop"));
        data.put("roundinterval", rs.getString("roundinterval"));
        data.put("graceperiod", rs.getString("graceperiod"));
        data.put("dockpenalty", rs.getString("dockpenalty"));
        data.put("lunchstart", rs.getString("lunchstart"));
        data.put("lunchstop", rs.getString("lunchstop"));
        data.put("lunchthreshold", rs.getString("lunchthreshold"));

        return data;
    }

    /**
     * Finds a shift by its ID, with its default daily schedule.
     *
     * @param shiftid the shift ID
     * @return the shift, or null if no shift has that ID
     * @throws DAOException if a database error occurs
     */
    public Shift find(int shiftid) {

        try {
            Connection conn = daoFactory.getConnection();

            try (PreparedStatement ps =
                    conn.prepareStatement(QUERY_FIND)) {

                ps.setInt(1, shiftid);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        HashMap<String, String> data =
                            getScheduleData(rs);

                        data.put("id", rs.getString("id"));
                        data.put("description",
                                rs.getString("description"));
                        data.put("dailyscheduleid",
                                rs.getString("dailyscheduleid"));

                        return new Shift(data);
                    }
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return null;
    }

    /**
     * Finds the shift assigned to the employee with the given badge.
     *
     * @param badge the employee's badge
     * @return the employee's shift, or null if none is found
     * @throws DAOException if a database error occurs
     */
    public Shift find(Badge badge) {

        if (badge == null) {
            return null;
        }

        try {
            Connection conn = daoFactory.getConnection();

            try (PreparedStatement ps =
                    conn.prepareStatement(QUERY_FIND_BY_BADGE)) {

                ps.setString(1, badge.getId());

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return find(rs.getInt("shiftid"));
                    }
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return null;
    }

    /**
     * Finds the employee's shift for the pay period containing the
     * given date, with any schedule overrides that apply to that
     * period. Badge-specific overrides take priority over ones that
     * apply to all employees.
     *
     * @param badge the employee's badge
     * @param date any date in the pay period
     * @return the shift with overrides applied, or null if none is found
     * @throws DAOException if a database error occurs
     */
    public Shift find(Badge badge, LocalDate date) {

        if (badge == null || date == null) {
            return null;
        }

        Shift shift = find(badge);

        if (shift == null) {
            return null;
        }

        LocalDate payPeriodStart = date.minusDays(
            date.getDayOfWeek().getValue() % 7
        );

        LocalDate payPeriodEnd = payPeriodStart.plusDays(7);

        try {
            Connection conn = daoFactory.getConnection();

            try (PreparedStatement ps =
                    conn.prepareStatement(QUERY_OVERRIDES)) {

                ps.setTimestamp(1,
                    Timestamp.valueOf(payPeriodEnd.atStartOfDay()));

                ps.setTimestamp(2,
                    Timestamp.valueOf(payPeriodStart.atStartOfDay()));

                ps.setString(3, badge.getId());

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        int day = rs.getInt("day");

                        if (day < 1 || day > 7) {
                            continue;
                        }

                        DayOfWeek dayOfWeek = DayOfWeek.of(day);

                        LocalDate scheduledDate =
                            payPeriodStart.plusDays(day);

                        if (day == 7) {
                            scheduledDate = payPeriodStart;
                        }

                        HashMap<String, String> data =
                            getScheduleData(rs);

                        DailySchedule schedule =
                            new DailySchedule(data);

                        Timestamp start = rs.getTimestamp("overridestart");
                        Timestamp end = rs.getTimestamp("overrideend");

                            boolean startsBeforeOrOnDay =
                            !start.toLocalDateTime().toLocalDate()
                            .isAfter(scheduledDate);

                        boolean endsAfterOrOnDay =
                        end == null ||
                        !end.toLocalDateTime().toLocalDate()
                         .isBefore(scheduledDate);

                        if (startsBeforeOrOnDay && endsAfterOrOnDay) {
                        shift.setDailySchedule(dayOfWeek, schedule);
                    }
                    }
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return shift;
    }
}
