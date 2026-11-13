package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.io.*;
import java.util.Properties;

/**
 * Loads database connection settings from the dao.properties file.
 * Each instance reads keys under a given prefix.
 */
public class DAOProperties {

    private static final String PROPERTIES_FILE = "dao.properties";
    private static final Properties PROPERTIES = new Properties();

    private final String prefix;

    static {

        try {

            InputStream file = DAOProperties.class.getResourceAsStream(PROPERTIES_FILE);
            PROPERTIES.load(file);

        } catch (IOException e) {
            throw new DAOException(e.getMessage());
        }

    }

    /**
     * Creates a property reader for the given prefix.
     *
     * @param prefix the prefix that comes before each key
     */
    public DAOProperties(String prefix) {

        this.prefix = prefix;

    }

    /**
     * Returns the value of a property under this reader's prefix.
     *
     * @param key the property name, without the prefix
     * @return the property value, or null if it is missing or blank
     */
    public String getProperty(String key) {

        String fullKey = prefix + "." + key;
        String property = PROPERTIES.getProperty(fullKey);

        if (property == null || property.trim().length() == 0) {
            property = null;
        }

        return property;

    }

}
