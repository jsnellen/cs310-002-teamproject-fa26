package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.*;
import java.io.IOException;
import java.io.Writer;

/** Represents a department and the time clock terminal assigned to it. */
public class Department implements Jsonable {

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
        return "#" + id + " (" + description
                + "), Terminal ID: " + terminalid;
    }

    /**
     * Returns this department as a JSON string.
     *
     * @return the JSON string
     */
    @Override
    public String toJson() {

        JsonObject json = toJsonObject();
        return Jsoner.serialize(json);

    }

    /**
     * Writes this department as JSON to the given writer.
     *
     * @param writable the writer to write to
     * @throws IOException if writing fails
     */
    @Override
    public void toJson(Writer writable) throws IOException {

        JsonObject json = toJsonObject();
        json.toJson(writable);

    }

    /**
     * Builds a JSON object containing this department's fields.
     *
     * @return the JSON object
     */
    private JsonObject toJsonObject() {

        JsonObject json = new JsonObject();

        json.put("id", id);
        json.put("description", description);
        json.put("terminalid", terminalid);

        return json;

    }

}

