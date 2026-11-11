package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.BadgeDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import java.time.*;
import java.util.*;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
// Aayan Pandit - preliminary setup complete.
// Kam Rice - preliminary setup complete.
// Oliver Porter - completed preliminary setup.
// Ayush Acharya - preliminary setup complete.
// Goldton Williams - preliminary setup complete.
/**
 * Entry point of the application. Tests the database connection by
 * looking up a badge.
 */
public class Main {

    /**
     * Connects to the database, finds a test badge, and prints it.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        
        // Test Database Connectivity.  First, get DAO objects ...

        DAOFactory daoFactory = new DAOFactory("tas.jdbc");
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        
        // ... then, attempt to find a badge ...

        Badge b = badgeDAO.find("C4F37EFF");
        
        // Output should be: "Test Badge: #C4F37EFF (Welch, Travis C)"
        
        System.err.println("Test Badge: " + b.toString());

    }

}
