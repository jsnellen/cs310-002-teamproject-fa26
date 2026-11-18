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
     *
     * @param id the unique numeric ID of the employee
     * @param badge the employee's ID badge
     * @param firstname the employee's first name
     * @param middlename the employee's middle name or initial
     * @param lastname the employee's last name
     * @param employeeType the employee's type
     * @param department the department the employee belongs to
     * @param active the date the employee became active
     * @param shift the shift the employee is assigned to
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

    /**
     * Returns the ID of the employee.
     *
     * @return the employee ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the employee's badge.
     *
     * @return the badge
     */
    public Badge getBadge() {
        return badge;
    }

    /**
     * Returns the employee's first name.
     *
     * @return the first name
     */
    public String getFirstname() {
        return firstname;
    }

    /**
     * Returns the employee's middle name or initial.
     *
     * @return the middle name
     */
    public String getMiddlename() {
        return middlename;
    }

    /**
     * Returns the employee's last name.
     *
     * @return the last name
     */
    public String getLastname() {
        return lastname;
    }

    /**
     * Returns the employee's type.
     *
     * @return the employee type
     */
    public EmployeeType getEmployeeType() {
        return employeeType;
    }

    /**
     * Returns the employee's department.
     *
     * @return the department
     */
    public Department getDepartment() {
        return department;
    }

    /**
     * Returns the employee's shift.
     *
     * @return the shift
     */
    public Shift getShift() {
        return shift;
    }

    /**
     * Returns the date the employee became active.
     *
     * @return the active date
     */
    public Timestamp getActive() {
        return active;
    }

    /**
     * Returns a string with the employee's ID, name, badge ID, type,
     * department, and active date.
     *
     * @return the formatted employee string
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

    /**
     * Returns this employee as a JSON string.
     *
     * @return the JSON string
     */
    @Override
    public String toJson() {

        JsonObject json = toJsonObject();
        return Jsoner.serialize(json);

    }

    /**
     * Writes this employee as JSON to the given writer.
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
     * Builds a JSON object containing this employee's fields.
     *
     * @return the JSON object
     */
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
