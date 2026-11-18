package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonKey;
import com.github.cliftonlabs.json_simple.JsonArray;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;

/**
 * Represents the employment type of an employee.
 */
public enum EmployeeType implements JsonKey {

    /** A temporary or part-time employee. */
    PART_TIME("Temporary / Part-Time"),

    /** A full-time employee. */
    FULL_TIME("Full-Time");

    /** The readable description of the employee type. */
    private final String description;

    private static final EmployeeType[] VALUES = values();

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

    // Version 2: JSON Key Implementation

    /**
     * Returns the JSON key for this type (its name in lowercase).
     *
     * @return the JSON key
     */
    @Override
    public String getKey() {
        return this.name().toLowerCase();
    }

    /**
     * Returns the JSON value for this type (its description).
     *
     * @return the description
     */
    @Override
    public Object getValue() {
        return this.description;
    }

    /**
     * Returns every employee type as a JSON array of ordinals, names, and descriptions.
     *
     * @return the JSON array as a string
     */
    public static String toJson() {

        JsonArray json = new JsonArray();

        for (EmployeeType type : VALUES) {

            JsonObject value = new JsonObject();

            value.put("ordinal", type.ordinal());
            value.put("name", type.name());
            value.put("description", type.description);

            json.add(value);

        }

        return Jsoner.serialize(json);

    }

}

