package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;
import java.util.zip.CRC32;

/**
 * Represents an employee ID badge.
 */
public class Badge implements Jsonable {

    /** The badge ID and the description (name of the badge holder). */
    private final String id;
    private String description;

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
     * Creates a new Badge with an ID generated from its description.
     *
     * @param description the description of the badge (the badge holder's name)
     */
    public Badge(String description) {
        this.description = description;

        CRC32 crc = new CRC32();
        crc.update(description.getBytes());

        long checksum = crc.getValue();
        this.id = String.format("%08X", checksum);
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
     * Updates the badge holder's description while preserving the badge ID.
     *
     * @param description the new badge description
     */
    public void setDescription(String description) {
        this.description = description;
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

    /**
     * Returns this badge as a JSON string.
     *
     * @return the JSON string
     */
    @Override
    public String toJson() {

        JsonObject json = toJsonObject();
        return Jsoner.serialize(json);

    }

    /**
     * Writes this badge as JSON to the given writer.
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
     * Builds a JSON object containing this badge's fields.
     *
     * @return the JSON object
     */
    private JsonObject toJsonObject() {

        JsonObject json = new JsonObject();

        json.put("id", id);
        json.put("description", description);

        return json;

    }

}