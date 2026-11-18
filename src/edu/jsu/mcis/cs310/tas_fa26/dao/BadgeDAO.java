package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import java.sql.*;

/**
 * Data access object for reading badges from the database.
 */
public class BadgeDAO {

    private static final String QUERY_FIND = "SELECT * FROM badge WHERE id = ?";
    private static final String QUERY_CREATE = "INSERT INTO badge (id, description) VALUES (?,?)";
    private static final String QUERY_DELETE = "DELETE FROM badge WHERE id = ?";
    private static final String QUERY_UPDATE = "UPDATE badge SET description = ? WHERE id = ?";

    private final DAOFactory daoFactory;

    /**
     * Creates a BadgeDAO that uses the factory's connection.
     *
     * @param daoFactory the factory that supplies the connection
     */
    BadgeDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }

    /**
     * Finds a badge by its ID.
     *
     * @param id the badge ID
     * @return the badge, or null if no badge has that ID
     * @throws DAOException if a database error occurs
     */
    public Badge find(String id) {

        Badge badge = null;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND);
                ps.setString(1, id);

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    while (rs.next()) {

                        String description = rs.getString("description");
                        badge = new Badge(id, description);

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

        return badge;

    }
    
    public boolean create (Badge badge){
    PreparedStatement ps = null;
    
    try{
        Connection conn = daoFactory.getConnection();
        ps = conn.prepareStatement(QUERY_CREATE);
        ps.setString(1, badge.getId());
        ps.setString(2, badge.getDescription());
        int rowsAffected = ps.executeUpdate();
        return rowsAffected == 1;
    }
    
    catch (SQLException e){
        throw new DAOException(e.getMessage());
    }
    
    finally{
        try{
            if(ps != null){
                ps.close();
            }
        } catch(SQLException e){
            throw new DAOException(e.getMessage());
        }
    }
    }
    
    public boolean delete (String id){
        PreparedStatement ps = null;
        
        try{
        Connection conn = daoFactory.getConnection();
        ps = conn.prepareStatement(QUERY_DELETE);
        ps.setString(1, id);
        int rowsAffected = ps.executeUpdate();
        return rowsAffected == 1;
       }
        
        catch (SQLException e){
        throw new DAOException(e.getMessage());
    }
        finally{
        try{
            if(ps != null){
                ps.close();
            }
        } catch(SQLException e){
            throw new DAOException(e.getMessage());
        }
    }
    }
    
    public boolean update (Badge badge){
        PreparedStatement ps = null;
    
        try{
        Connection conn = daoFactory.getConnection();
         ps = conn.prepareStatement(QUERY_UPDATE);
         ps.setString(1, badge.getDescription());
         ps.setString(2, badge.getId());
         int rowsAffected = ps.executeUpdate();
         return rowsAffected == 1;
        }
        
        catch (SQLException e){
        throw new DAOException(e.getMessage());
        }   
        finally{
        try{
            if(ps != null){
                ps.close();
            }
        } catch(SQLException e){
            throw new DAOException(e.getMessage());
        }
        }
    }
        
    

}
