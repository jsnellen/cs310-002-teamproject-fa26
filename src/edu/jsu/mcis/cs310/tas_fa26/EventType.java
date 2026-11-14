package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonKey;
import com.github.cliftonlabs.json_simple.JsonArray;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;

/**
 * Represents the type of event recorded by a punch.
 */
public enum EventType implements JsonKey {

    CLOCK_OUT("CLOCK OUT"),
    CLOCK_IN("CLOCK IN"),
    TIME_OUT("TIME OUT");

    private final String description;
    private static final EventType[] VALUES = values();

    private EventType(String d) {
        description = d;
    }

    @Override
    public String toString() {
        return description;
    }

    @Override
    public String getKey() {
        return this.name().toLowerCase();
    }

    @Override
    public Object getValue() {
        return description;
    }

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

