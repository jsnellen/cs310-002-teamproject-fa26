package edu.jsu.mcis.cs310.tas_sp26;

public class Department {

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
        return "#" + id + " (" + description + "), Terminal ID: " + terminalid;
    }
}
