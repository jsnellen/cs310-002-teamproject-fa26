package edu.jsu.mcis.cs310.tas_fa26.dao;

/**
 * Unchecked exception thrown when a database operation fails.
 */
public class DAOException extends RuntimeException {

    /**
     * Creates a new exception with the given message.
     *
     * @param message a description of the error
     */
    public DAOException(String message) {
        super(message);
    }

}
