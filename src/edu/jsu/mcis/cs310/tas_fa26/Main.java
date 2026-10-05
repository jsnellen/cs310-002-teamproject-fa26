package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.BadgeDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import java.time.*;
import java.util.*;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
// Aayan Pandit - preliminary setup complete.
<<<<<<< HEAD
// Oliver Porter - completed preliminary setup. 
=======
// Oliver Porter - completed preliminary setup.
// Ayush Acharya - preliminary setup complete.
>>>>>>> c4f2b56727eec8668fe677a8ff5e2e68297a5b75
public class Main {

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
