package edu.jsu.mcis.cs310.tas_fa26;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;

/**
 * Represents an employee, including their badge, name, employee type,
 * department, and assigned shift.
 */
public class Employee {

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
}