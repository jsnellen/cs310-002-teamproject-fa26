package edu.jsu.mcis.cs310.tas_fa26;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;

/**
 * Represents an employee's absenteeism percentage for one pay period.
 */
public class Absenteeism {

    /** The employee this record belongs to. */
    private final Employee employee;
    /** The start date (Sunday) of the pay period. */
    private final LocalDate payperiod;
    /** The absenteeism percentage for the pay period. */
    private final BigDecimal percentage;

    /**
     * Creates a new Absenteeism record. The given date is moved back to the
     * Sunday that starts its pay period.
     *
     * @param employee the employee this record belongs to
     * @param date any date within the pay period
     * @param percentage the absenteeism percentage for the pay period
     */
    public Absenteeism(Employee employee, LocalDate date,
                       BigDecimal percentage) {

        this.employee = employee;
        this.payperiod = date.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        this.percentage = percentage;
    }

    /**
     * Returns the employee this record belongs to.
     *
     * @return the employee
     */
    public Employee getEmployee() {
        return employee;
    }

    /**
     * Returns the start date of the pay period.
     *
     * @return the pay period start date
     */
    public LocalDate getPayperiod() {
        return payperiod;
    }

    /**
     * Returns the absenteeism percentage.
     *
     * @return the absenteeism percentage
     */
    public BigDecimal getPercentage() {
        return percentage;
    }

    /**
     * Returns a string with the badge ID, pay period start date, and
     * absenteeism percentage (rounded to two decimal places).
     *
     * @return the formatted absenteeism string
     */
    @Override
    public String toString() {

        DateTimeFormatter format =
                DateTimeFormatter.ofPattern("MM-dd-yyyy");

        return "#" + employee.getBadge().getId()
                + " (Pay Period Starting "
                + payperiod.format(format)
                + "): "
                + percentage.setScale(2, RoundingMode.HALF_UP).toPlainString()
                + "%";
    }
}