package edu.jsu.mcis.cs310.tas_fa26;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.io.IOException;
import java.io.Writer;

import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;

/**
 * Represents an employee, including their badge, name, employee type,
 * department, and assigned shift.
 */
public class Employee implements Jsonable {

    /** The unique numeric ID of the employee. */
    private final int id;

    /** The employee's ID badge. */
    private final Badge badge;

    /** The employee's first name. */
    private final String firstname;

    /** The employee's middle name or initial. */
    private final String middlename;

    /** The employee's last name. */
    private final String lastname;

    /** The employee's type (part-time or full-time). */
    private final EmployeeType employeeType;

    /** The department the employee belongs to. */
    private final Department department;

    /** The shift the employee is assigned to. */
    private final Shift shift;

    /** The date the employee became active. */
    private final Timestamp active;

    /**
     * Creates a new Employee.
     */
    public Employee(int id, Badge badge, String firstname, String middlename,
                    String lastname, EmployeeType employeeType,
                    Department department, Timestamp active, Shift shift) {

        this.id = id;
        this.badge = badge;
        this.firstname = firstname;
        this.middlename = middlename;
        this.lastname = lastname;
        this.employeeType = employeeType;
        this.department = department;
        this.active = active;
        this.shift = shift;
    }

    public int getId() {
        return id;
    }

    public Badge getBadge() {
        return badge;
    }

    public String getFirstname() {
        return firstname;
    }

    public String getMiddlename() {
        return middlename;
    }

    public String getLastname() {
        return lastname;
    }

    public EmployeeType getEmployeeType() {
        return employeeType;
    }

    public Department getDepartment() {
        return department;
    }

    public Shift getShift() {
        return shift;
    }

    public Timestamp getActive() {
        return active;
    }

    /**
     * Returns a formatted description of the employee.
     */
    @Override
    public String toString() {

        SimpleDateFormat format = new SimpleDateFormat("MM/dd/yyyy");

        return "ID #" + id + ": "
                + lastname + ", "
                + firstname + " "
                + middlename
                + " (" + "#" + badge.getId() + "), "
                + "Type: " + employeeType
                + ", Department: " + department.getDescription()
                + ", Active: " + format.format(active);
    }

    // Version 2: JSON Serialization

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

        SimpleDateFormat dateFormat =
                new SimpleDateFormat("MM/dd/yyyy");

        json.put("id", id);
        json.put("firstname", firstname);
        json.put("middlename", middlename);
        json.put("lastname", lastname);

        json.put("employeetype", employeeType.toString());

        json.put("active",
                active != null ? dateFormat.format(active) : null);

        json.put("inactive", null);

        // Nested Badge object
        json.put("badge",
                badge != null
                    ? Jsoner.deserialize(badge.toJson(), new JsonObject())
                    : null);

        // Nested Department object
        json.put("department",
                department != null
                    ? Jsoner.deserialize(department.toJson(), new JsonObject())
                    : null);

        // Nested Shift object
        json.put("shift",
                shift != null
                    ? Jsoner.deserialize(shift.toJson(), new JsonObject())
                    : null);

        return json;

    }

}
