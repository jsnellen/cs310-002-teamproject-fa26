package edu.jsu.mcis.cs310.tas_fa26;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.io.IOException;
import java.io.Writer;
import java.time.LocalDateTime;
import java.util.Map;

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
    private Badge badge;

    /** The employee's first name. */
    private String firstname;

    /** The employee's middle name or initial. */
    private String middlename;

    /** The employee's last name. */
    private String lastname;

    /** The employee's type (part-time or full-time). */
    private EmployeeType employeeType;

    /** The department the employee belongs to. */
    private Department department;

    /** The shift the employee is assigned to. */
    private Shift shift;

    /** The date the employee became active. */
    private Timestamp active;

    /** The date the employee became inactive, or null if still active. */
    private Timestamp inactive;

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
        this.inactive = null;
    }

    /**
     * Creates an Employee from an associative collection of parameters.
     *
     * New employees may omit the ID because the database assigns it.
     * Dates may be supplied as LocalDateTime or Timestamp objects.
     *
     * @param params the employee's field values
     */
    public Employee(Map<String, Object> params) {

        this.id = params.get("id") == null
                ? 0 : ((Number) params.get("id")).intValue();

        this.badge = (Badge) params.get("badge");
        this.firstname = (String) params.get("firstname");
        this.middlename = (String) params.get("middlename");
        this.lastname = (String) params.get("lastname");
        this.employeeType = (EmployeeType) params.get("employeetype");
        this.department = (Department) params.get("department");
        this.shift = (Shift) params.get("shift");

        this.active = toTimestamp(params.get("active"));
        this.inactive = toTimestamp(params.get("inactive"));
    }

    /**
     * Converts a supported date value to a Timestamp.
     *
     * @param value a LocalDateTime, Timestamp, or null
     * @return the timestamp, or null
     */
    private static Timestamp toTimestamp(Object value) {

        if (value == null) {
            return null;
        }

        if (value instanceof Timestamp) {
            return (Timestamp) value;
        }

        if (value instanceof LocalDateTime) {
            return Timestamp.valueOf((LocalDateTime) value);
        }

        throw new IllegalArgumentException(
                "Employee dates must be LocalDateTime or Timestamp objects.");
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
     * Updates the employee's badge.
     *
     * @param badge the new badge
     */
    public void setBadge(Badge badge) {
        this.badge = badge;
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
     * Updates the employee's first name.
     *
     * @param firstname the new first name
     */
    public void setFirstname(String firstname) {
        this.firstname = firstname;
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
     * Updates the employee's middle name or initial.
     *
     * @param middlename the new middle name
     */
    public void setMiddlename(String middlename) {
        this.middlename = middlename;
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
     * Updates the employee's last name.
     *
     * @param lastname the new last name
     */
    public void setLastname(String lastname) {
        this.lastname = lastname;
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
     * Updates the employee's type.
     *
     * @param employeeType the new employee type
     */
    public void setEmployeetype(EmployeeType employeeType) {
        this.employeeType = employeeType;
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
     * Updates the employee's department.
     *
     * @param department the new department
     */
    public void setDepartment(Department department) {
        this.department = department;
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
     * Updates the employee's assigned shift.
     *
     * @param shift the new shift
     */
    public void setShift(Shift shift) {
        this.shift = shift;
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
     * Updates the date the employee became active.
     *
     * @param active the new active date
     */
    public void setActive(LocalDateTime active) {
        this.active = active == null ? null : Timestamp.valueOf(active);
    }

    /**
     * Returns the date the employee became inactive.
     *
     * @return the inactive date, or null if still active
     */
    public Timestamp getInactive() {
        return inactive;
    }

    /**
     * Updates the date the employee became inactive.
     *
     * @param inactive the new inactive date, or null if still active
     */
    public void setInactive(LocalDateTime inactive) {
        this.inactive = inactive == null ? null : Timestamp.valueOf(inactive);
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

        json.put("employeetype",
                employeeType != null ? employeeType.toString() : null);

        json.put("active",
                active != null ? dateFormat.format(active) : null);

        json.put("inactive",
                inactive != null ? dateFormat.format(inactive) : null);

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