package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Department;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Data access object for reading and creating punches
 * (rows in the event table).
 */
public class PunchDAO {

    private static final String QUERY_FIND =
        "SELECT * FROM event WHERE id = ?";

    private static final String QUERY_CREATE =
        "INSERT INTO event (terminalid, badgeid, timestamp, eventtypeid) VALUES (?, ?, ?, ?)";

    private static final String QUERY_LIST =
            "SELECT id FROM event WHERE badgeid = ? AND DATE(`timestamp`) = ? ORDER BY `timestamp`";

    private static final String QUERY_NEXT_DAY_FIRST =
            "SELECT id FROM event WHERE badgeid = ? AND DATE(`timestamp`) = ? ORDER BY `timestamp` LIMIT 1";

    private final DAOFactory daoFactory;

    /**
     * Creates a PunchDAO that uses the factory's connection.
     *
     * @param daoFactory the factory that supplies the connection
     */
    public PunchDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    /**
     * Finds a punch by its ID.
     *
     * @param id the punch ID
     * @return the punch, or null if no punch has that ID
     * @throws DAOException if a database error occurs
     */
    public Punch find(int id) {

        BadgeDAO badgeDao = daoFactory.getBadgeDAO();
        Punch punch = null;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND);
                ps.setInt(1, id);

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    while (rs.next()) {

                        int terminalid = rs.getInt("terminalid");
                        Badge badge = badgeDao.find(rs.getString("badgeid"));
                        LocalDateTime originaltimestamp =
                            rs.getTimestamp("timestamp").toLocalDateTime();

                        EventType punchtype =
                            EventType.values()[rs.getInt("eventtypeid")];

                        punch = new Punch(id, terminalid, badge, originaltimestamp, punchtype);

                    }

                }

            }

        } catch (SQLException e) {

            throw new DAOException(e.getMessage());

        } finally {

            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

        }

        return punch;
    }

    /**
     * Retrieves all punches for a badge on a given day, in
     * chronological order. Includes a closing punch on the next day
     * for an overnight pair.
     *
     * @param badge the employee's badge
     * @param date the day to retrieve
     * @return the punches for that day
     * @throws DAOException if a database error occurs
     */
    public ArrayList<Punch> list(Badge badge, LocalDate date) {

        ArrayList<Punch> punches = new ArrayList<>();

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                // All punches for the day, ordered by original timestamp
                ps = conn.prepareStatement(QUERY_LIST);
                ps.setString(1, badge.getId());
                ps.setDate(2, java.sql.Date.valueOf(date));
                rs = ps.executeQuery();

                while (rs.next()) {
                    punches.add(find(rs.getInt("id")));
                }

                rs.close();
                ps.close();

                // First punch of the next day, added only if it closes a pair
                ps = conn.prepareStatement(QUERY_NEXT_DAY_FIRST);
                ps.setString(1, badge.getId());
                ps.setDate(2, java.sql.Date.valueOf(date.plusDays(1)));
                rs = ps.executeQuery();

                if (rs.next()) {

                    Punch next = find(rs.getInt("id"));
                    EventType type = next.getPunchtype();

                    if (type == EventType.CLOCK_OUT || type == EventType.TIME_OUT) {
                        punches.add(next);
                    }

                }

            }

        } catch (SQLException e) {

            throw new DAOException(e.getMessage());

        } finally {

            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

        }

        return punches;
    }
    /**
     * Retrieves punches from the beginning date through the ending date.
     * Includes a closing punch on the following day for an overnight pair.
     *
     * @param badge the employee's badge
     * @param begin the first date to include
     * @param end the last date to include
     * @return punches in chronological order
     */
    public ArrayList<Punch> list(
            Badge badge, LocalDate begin, LocalDate end) {

        if (end.isBefore(begin)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date.");
        }

        ArrayList<Punch> punches = new ArrayList<>();
        Connection conn = daoFactory.getConnection();

        String query = "SELECT id FROM event "
                + "WHERE badgeid = ? "
                + "AND `timestamp` >= ? AND `timestamp` < ? "
                + "ORDER BY `timestamp`, id";

        try {

            try (PreparedStatement ps = conn.prepareStatement(query)) {

                ps.setString(1, badge.getId());
                ps.setTimestamp(2, java.sql.Timestamp.valueOf(
                        begin.atStartOfDay()));
                ps.setTimestamp(3, java.sql.Timestamp.valueOf(
                        end.plusDays(1).atStartOfDay()));

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        punches.add(find(rs.getInt("id")));
                    }
                }
            }

            // Check for an overnight closing punch only if still clocked in.
            if (!punches.isEmpty()
                    && punches.get(punches.size() - 1).getPunchtype()
                    == EventType.CLOCK_IN) {

                try (PreparedStatement ps =
                        conn.prepareStatement(QUERY_NEXT_DAY_FIRST)) {

                    ps.setString(1, badge.getId());
                    ps.setDate(2, java.sql.Date.valueOf(end.plusDays(1)));

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {

                            Punch next = find(rs.getInt("id"));
                            EventType type = next.getPunchtype();

                            if (type == EventType.CLOCK_OUT
                                    || type == EventType.TIME_OUT) {
                                punches.add(next);
                            }
                        }
                    }
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return punches;
    }

    /**
     * Saves a new punch. The punch is saved only if it came from
     * terminal 0 or from the terminal of the employee's department.
     *
     * @param punch the punch to save
     * @return the new punch's ID, or 0 if it was not saved
     */
    public int create(Punch punch) {

        int id = 0;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                boolean authorized = false;
                int punchTerminalId = punch.getTerminalid();

                if (punchTerminalId == 0) {

                    authorized = true;

                } else {

                    EmployeeDAO employeeDAO = daoFactory.getEmployeeDAO();
                    Employee employee = employeeDAO.find(punch.getBadge());
                    Department department = employee.getDepartment();

                    if (department != null &&
                        punchTerminalId == department.getTerminalid()) {
                        authorized = true;
                    }

                }

                if (authorized) {

                    ps = conn.prepareStatement(QUERY_CREATE, Statement.RETURN_GENERATED_KEYS);
                    ps.setInt(1, punch.getTerminalid());
                    ps.setString(2, punch.getBadge().getId());
                    ps.setTimestamp(3, java.sql.Timestamp.valueOf(punch.getOriginaltimestamp()));
                    ps.setInt(4, punch.getPunchtype().ordinal());

                    int rows = ps.executeUpdate();

                    if (rows == 1) {

                        rs = ps.getGeneratedKeys();

                        if (rs.next()) {
                            id = rs.getInt(1);
                        }

                    }

                }

            }

        } catch (SQLException e) {

            return 0;

        } finally {

            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

        }

        return id;
    }

}