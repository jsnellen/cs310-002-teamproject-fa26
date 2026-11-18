package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonKey;
import com.github.cliftonlabs.json_simple.JsonArray;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;

/**
 * Represents the kind of adjustment made to a punch when it is adjusted
 * to the rules of a shift.
 */
public enum PunchAdjustmentType implements JsonKey {

    /** No adjustment was needed. */
    NONE("None"),
    /** The punch was moved to the start of the shift. */
    SHIFT_START("Shift Start"),
    /** The punch was moved to the end of the shift. */
    SHIFT_STOP("Shift Stop"),
    /** The punch was moved by the shift's dock penalty. */
    SHIFT_DOCK("Shift Dock"),
    /** The punch was moved to the start of the lunch break. */
    LUNCH_START("Lunch Start"),
    /** The punch was moved to the end of the lunch break. */
    LUNCH_STOP("Lunch Stop"),
    /** The punch was rounded to the nearest round interval. */
    INTERVAL_ROUND("Interval Round");

    /** The readable description of the adjustment type. */
    private final String description;
    private static final PunchAdjustmentType[] VALUES = values();

    /**
     * Creates an adjustment type with the given description.
     *
     * @param d the description of the adjustment type
     */
    private PunchAdjustmentType(String d) {
        description = d;
    }

    /**
     * Returns the readable description of the adjustment type.
     *
     * @return the description of the adjustment type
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
     * Returns every adjustment type as a JSON array of ordinals, names, and descriptions.
     *
     * @return the JSON array as a string
     */
    public static String toJson() {

        JsonArray json = new JsonArray();

        for (PunchAdjustmentType type : VALUES) {

            JsonObject value = new JsonObject();

            value.put("ordinal", type.ordinal());
            value.put("name", type.name());
            value.put("description", type.description);

            json.add(value);
        }

        return Jsoner.serialize(json);
    }
}

