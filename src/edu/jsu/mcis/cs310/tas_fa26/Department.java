package edu.jsu.mcis.cs310.tas_fa26;

/**
 * Represents a department and the time clock terminal assigned to it.
 */
public class Department {

    /** The unique numeric ID of the department. */
    private final int id;
    /** The name or description of the department. */
    private final String description;
    /** The ID of the time clock terminal assigned to the department. */
    private final int terminalid;

    /**
     * Creates a new Department.
     *
     * @param id the unique numeric ID of the department
     * @param description the name or description of the department
     * @param terminalid the ID of the department's time clock terminal
     */
    public Department(int id, String description, int terminalid) {
        this.id = id;
        this.description = description;
        this.terminalid = terminalid;
    }

    /**
     * Returns the ID of the department.
     *
     * @return the department ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the description of the department.
     *
     * @return the department description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the ID of the department's time clock terminal.
     *
     * @return the terminal ID
     */
    public int getTerminalid() {
        return terminalid;
    }

    /**
     * Returns a string with the department's ID, description, and terminal ID.
     *
     * @return the formatted department string
     */
    @Override
    public String toString() {
        return "#" + id + " (" + description + "), Terminal ID: " + terminalid;
    }
}
