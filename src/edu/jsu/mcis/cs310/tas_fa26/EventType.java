package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonKey;
import com.github.cliftonlabs.json_simple.JsonArray;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;

/**
 * Represents the type of event recorded by a punch.
 */
public enum EventType implements JsonKey {

    /** An employee clocking out. */
    CLOCK_OUT("CLOCK OUT"),
    /** An employee clocking in. */
    CLOCK_IN("CLOCK IN"),
    /** A time-out event. */
    TIME_OUT("TIME OUT");

    /** The readable description of the event type. */
    private final String description;
    private static final EventType[] VALUES = values();

    /**
     * Creates an event type with the given description.
     *
     * @param d the description of the event type
     */
    private EventType(String d) {
        description = d;
    }

    /**
     * Returns the readable description of the event type.
     *
     * @return the description of the event type
     */
    @Override
    public String toString() {
        return description;
    }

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
        return description;
    }

    /**
     * Returns every event type as a JSON array of ordinals, names, and descriptions.
     *
     * @return the JSON array as a string
     */
    public static String toJson() {

        JsonArray json = new JsonArray();

        for (EventType type : VALUES) {

            JsonObject value = new JsonObject();

            value.put("ordinal", type.ordinal());
            value.put("name", type.name());
            value.put("description", type.description);

            json.add(value);
        }

        return Jsoner.serialize(json);
    }
}

