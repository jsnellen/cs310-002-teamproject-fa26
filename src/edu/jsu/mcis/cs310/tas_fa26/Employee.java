package edu.jsu.mcis.cs310.tas_fa26;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;

public class Employee {

    private final int id;
    private final Badge badge;
    private final String firstname;
    private final String middlename;
    private final String lastname;
    private final EmployeeType employeeType;
    private final Department department;
    private final Shift shift;
    private final Timestamp active;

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