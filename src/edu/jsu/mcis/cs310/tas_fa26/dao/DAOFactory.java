package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.sql.*;

/**
 * Opens the database connection and creates the DAO objects
 * that share it.
 */
public final class DAOFactory {

    private static final String PROPERTY_URL = "url";
    private static final String PROPERTY_USERNAME = "username";
    private static final String PROPERTY_PASSWORD = "password";

    private final String url, username, password;
    
    private Connection conn = null;

    /**
     * Reads the connection settings and connects to the database.
     *
     * @param prefix the prefix of the settings in dao.properties
     * @throws DAOException if the connection fails
     */
    public DAOFactory(String prefix) {

        DAOProperties properties = new DAOProperties(prefix);

        this.url = properties.getProperty(PROPERTY_URL);
        this.username = properties.getProperty(PROPERTY_USERNAME);
        this.password = properties.getProperty(PROPERTY_PASSWORD);

        try {
            conn = DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

    }

    /**
     * Returns the shared database connection.
     *
     * @return the open connection
     */
    Connection getConnection() {
        return conn;
    }

    /**
     * Creates a DAO for badges.
     *
     * @return a new BadgeDAO
     */
    public BadgeDAO getBadgeDAO() {
        return new BadgeDAO(this);
    }
    
    /**
     * Creates a DAO for shifts.
     *
     * @return a new ShiftDAO
     */
    public ShiftDAO getShiftDAO(){
        return new ShiftDAO(this);
    }
    
    /**
     * Creates a DAO for departments.
     *
     * @return a new DepartmentDAO
     */
    public DepartmentDAO getDepartmentDAO() {
        return new DepartmentDAO(this);
    }

    /**
     * Creates a DAO for punches.
     *
     * @return a new PunchDAO
     */
    public PunchDAO getPunchDAO() { return new PunchDAO(this);
    }

    /**
     * Creates a DAO for employees.
     *
     * @return a new EmployeeDAO
     */
    public EmployeeDAO getEmployeeDAO() {
        return new EmployeeDAO(this);
    }
    
    /**
     * Creates a DAO for absenteeism records.
     *
     * @return a new AbsenteeismDAO
     */
    public AbsenteeismDAO getAbsenteeismDAO() {
        return new AbsenteeismDAO(this);
    }

    
    /**
    * Creates a DAO for reports.
    *
    * @return a new ReportDAO
        */
    public ReportDAO getReportDAO() {
        return new ReportDAO(this);
    }
}
