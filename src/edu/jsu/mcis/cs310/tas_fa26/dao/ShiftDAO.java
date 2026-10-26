package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.sql.*;
import java.util.HashMap;

public class ShiftDAO {

    private static final String QUERY_FIND =
        "SELECT * FROM shift WHERE id = ?";

    private static final String QUERY_FIND_BY_BADGE =
        "SELECT shiftid FROM employee WHERE badgeid = ?";

    private final DAOFactory daoFactory;

    public ShiftDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    public Shift find(int shiftid) {

        Shift shift = null;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND);
                ps.setInt(1, shiftid);

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    while (rs.next()) {

                        HashMap<String, String> shiftData = new HashMap<>();

                        shiftData.put("id", rs.getString("id"));
                        shiftData.put("description", rs.getString("description"));
                        shiftData.put("shiftstart", rs.getString("shiftstart"));
                        shiftData.put("shiftstop", rs.getString("shiftstop"));
                        shiftData.put("lunchstart", rs.getString("lunchstart"));
                        shiftData.put("lunchstop", rs.getString("lunchstop"));
                        shiftData.put("roundinterval", rs.getString("roundinterval"));
                        shiftData.put("graceperiod", rs.getString("graceperiod"));
                        shiftData.put("dockpenalty", rs.getString("dockpenalty"));
                        shiftData.put("lunchthreshold", rs.getString("lunchthreshold"));

                        shift = new Shift(shiftData);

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

        return shift;
    }

    public Shift find(Badge badge) {

        Shift shift = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND_BY_BADGE);
                ps.setString(1, badge.getId());

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    while (rs.next()) {

                        int shiftid = rs.getInt("shiftid");
                      
                        shift = find(shiftid);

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

        return shift;
    }
}
