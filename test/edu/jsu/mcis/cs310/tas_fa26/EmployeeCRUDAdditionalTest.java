package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import org.junit.*;
import static org.junit.Assert.*;

/**
 * Additional tests for employee creation, updates, and deletion.
 */
public class EmployeeCRUDAdditionalTest {

    private DAOFactory daoFactory;

    @Before
    public void setup() {
        daoFactory = new DAOFactory("tas.jdbc");
    }

    /**
     * Constructs an employee using the parameter collection constructor.
     *
     * @param badge the employee's badge
     * @return a new employee ready for insertion
     */
    private Employee newEmployee(Badge badge) {

        HashMap<String, Object> params = new HashMap<>();

        params.put("badge", badge);
        params.put("firstname", "Avery");
        params.put("middlename", "Lee");
        params.put("lastname", "Test");
        params.put("employeetype", EmployeeType.FULL_TIME);
        params.put("department", daoFactory.getDepartmentDAO().find(5));
        params.put("shift", daoFactory.getShiftDAO().find(1));
        params.put("active", LocalDateTime.of(2020, 1, 6, 8, 0));

        return new Employee(params);
    }

    /**
     * Removes records left by an earlier run of the same test.
     *
     * @param badge the test badge
     */
    private void cleanup(Badge badge) {

        EmployeeDAO employeeDAO = daoFactory.getEmployeeDAO();
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();

        Employee employee = employeeDAO.find(badge);

        if (employee != null) {
            employeeDAO.delete(employee.getId());
        }

        badgeDAO.delete(badge.getId());
    }

    /**
     * Verifies that name changes and dates survive a database round trip,
     * including changing an inactive employee back to active.
     */
    @Test
    public void testUpdateNamesAndClearInactiveDate() {

        EmployeeDAO employeeDAO = daoFactory.getEmployeeDAO();
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();

        Badge badge = new Badge("Employee CRUD Additional Names Test");
        cleanup(badge);

        try {
            assertTrue(badgeDAO.create(badge));

            Integer id = employeeDAO.create(newEmployee(badge));
            assertNotNull("Employee insertion should return an ID.", id);

            Employee employee = employeeDAO.find(id);
            assertNotNull(employee);

            LocalDateTime active =
                    LocalDateTime.of(2021, 2, 3, 9, 15);

            LocalDateTime inactive =
                    LocalDateTime.of(2024, 6, 7, 16, 30);

            employee.setFirstname("Jordan");
            employee.setMiddlename(null);
            employee.setLastname("Updated");
            employee.setActive(active);
            employee.setInactive(inactive);

            assertTrue(employeeDAO.update(employee));

            Employee updated = employeeDAO.find(id);
            assertNotNull(updated);

            assertEquals("Jordan", updated.getFirstname());
            assertNull(updated.getMiddlename());
            assertEquals("Updated", updated.getLastname());

            assertEquals(active, updated.getActive().toLocalDateTime());
            assertNotNull(updated.getInactive());
            assertEquals(inactive, updated.getInactive().toLocalDateTime());

            // Reactivate the employee by clearing the inactive date.
            updated.setInactive(null);

            assertTrue(employeeDAO.update(updated));

            Employee reactivated = employeeDAO.find(id);
            assertNotNull(reactivated);
            assertNull(reactivated.getInactive());

        } finally {
            cleanup(badge);
        }
    }

    /**
     * Verifies that deletion preserves the badge and that operations on
     * the deleted employee return false.
     */
    @Test
    public void testDeleteTwiceAndUpdateDeletedEmployee() {

        EmployeeDAO employeeDAO = daoFactory.getEmployeeDAO();
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();

        Badge badge = new Badge("Employee CRUD Additional Delete Test");
        cleanup(badge);

        try {
            assertTrue(badgeDAO.create(badge));

            Integer id = employeeDAO.create(newEmployee(badge));
            assertNotNull("Employee insertion should return an ID.", id);

            Employee employee = employeeDAO.find(id);
            assertNotNull(employee);

            assertTrue(employeeDAO.delete(id));
            assertNull(employeeDAO.find(id));

            // Deleting an employee must not delete the associated badge.
            assertNotNull(badgeDAO.find(badge.getId()));

            // No employee row remains for either operation to affect.
            assertFalse(employeeDAO.delete(id));

            employee.setLastname("No Longer Exists");
            assertFalse(employeeDAO.update(employee));

        } finally {
            cleanup(badge);
        }
    }

}