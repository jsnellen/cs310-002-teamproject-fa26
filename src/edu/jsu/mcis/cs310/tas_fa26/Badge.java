package edu.jsu.mcis.cs310.tas_fa26;

/**
 * Represents an employee ID badge.
 */
public class Badge {

    /** The badge ID and the description (name of the badge holder). */
    private final String id, description;

    /**
     * Creates a new Badge.
     *
     * @param id the badge ID
     * @param description the description of the badge (the badge holder's name)
     */
    public Badge(String id, String description) {
        this.id = id;
        this.description = description;
    }

    /**
     * Returns the badge ID.
     *
     * @return the badge ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the description of the badge.
     *
     * @return the badge description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns a string with the badge ID and description.
     *
     * @return the formatted badge string
     */
    @Override
    public String toString() {

        StringBuilder s = new StringBuilder();

        s.append('#').append(id).append(' ');
        s.append('(').append(description).append(')');

        return s.toString();

    }

}
