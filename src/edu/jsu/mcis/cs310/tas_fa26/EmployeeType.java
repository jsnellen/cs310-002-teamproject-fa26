package edu.jsu.mcis.cs310.tas_fa26;

/**
 * Represents the employment type of an employee.
 */
public enum EmployeeType {

    /** A temporary or part-time employee. */
    PART_TIME("Temporary / Part-Time"),
    /** A full-time employee. */
    FULL_TIME("Full-Time");
    /** The readable description of the employee type. */
    private final String description;

    /**
     * Creates an employee type with the given description.
     *
     * @param d the description of the employee type
     */
    private EmployeeType(String d) {
        description = d;
    }

    /**
     * Returns the readable description of the employee type.
     *
     * @return the description of the employee type
     */
    @Override
    public String toString() {
        return description;
    }
    
}
