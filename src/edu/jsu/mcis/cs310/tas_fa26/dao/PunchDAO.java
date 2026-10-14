package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class PunchDAO {

    private static final String QUERY_FIND =
            "SELECT * FROM event WHERE id = ?";

    private final DAOFactory daoFactory;

    PunchDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    public Punch find(int id) {

        Punch punch = null;
        PreparedStatement statement = null;
        ResultSet results = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                statement = conn.prepareStatement(QUERY_FIND);
                statement.setInt(1, id);
                results = statement.executeQuery();

                if (results.next()) {
                    punch = buildPunch(results);
                }

            }

        }
        catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }
        finally {
            closeQuietly(results, statement);
        }

        return punch;

    }

    private Punch buildPunch(ResultSet results) throws SQLException {

        int punchId = results.getInt("id");
        int terminalId = results.getInt("terminalid");
        String badgeId = results.getString("badgeid");

        LocalDateTime timestamp =
                results.getObject("timestamp", LocalDateTime.class);

        EventType punchType =
                EventType.values()[results.getInt("eventtypeid")];

        BadgeDAO badgeDao = daoFactory.getBadgeDAO();
        Badge badge = badgeDao.find(badgeId);

        return new Punch(punchId, terminalId, badge, timestamp, punchType);

    }

    private void closeQuietly(ResultSet results, PreparedStatement statement) {

        try {

            if (results != null) {
                results.close();
            }

            if (statement != null) {
                statement.close();
            }

        }
        catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

    }

}