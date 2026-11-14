package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.*;
import java.io.IOException;
import java.io.Writer;

public class Department implements Jsonable {

    private final int id;
    private final String description;
    private final int terminalid;

    public Department(int id, String description, int terminalid) {
        this.id = id;
        this.description = description;
        this.terminalid = terminalid;
    }

    public int getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public int getTerminalid() {
        return terminalid;
    }

    @Override
    public String toString() {
        return "#" + id + " (" + description
                + "), Terminal ID: " + terminalid;
    }

    @Override
    public String toJson() {

        JsonObject json = toJsonObject();
        return Jsoner.serialize(json);

    }

    @Override
    public void toJson(Writer writable) throws IOException {

        JsonObject json = toJsonObject();
        json.toJson(writable);

    }

    private JsonObject toJsonObject() {

        JsonObject json = new JsonObject();

        json.put("id", id);
        json.put("description", description);
        json.put("terminalid", terminalid);

        return json;

    }

}

