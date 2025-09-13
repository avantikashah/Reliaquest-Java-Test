package com.challenge.api.service;

import static org.junit.jupiter.api.Assertions.*;

import com.challenge.api.model.Employee;
import com.challenge.api.model.EmployeeImpl;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Test suite for the Employee Service layer. These tests verify the core business logic
 * for managing employee data, ensuring we can reliably create and retrieve employee records.
 *
 * I've included tests for both successful scenarios and edge cases to make sure our
 * service is robust and handles invalid data appropriately.
 */
class EmployeeServiceTest {

    /**
     * Verifies that we can retrieve all employees from the service.
     * Since we initialize the service with some mock data, this test ensures
     * we get back a non-empty list of employees.
     */
    @Test
    void testGetAllEmployees() {
        EmployeeService service = new EmployeeService();
        List<Employee> employees = service.getAllEmployees();
        assertNotNull(employees, "Employee list should not be null");
        assertFalse(employees.isEmpty(), "Should have at least one employee from initialization");
    }

    /**
     * Tests the retrieval of a specific employee by their UUID.
     * This is a key functionality as it's used by the REST API to fetch
     * individual employee details.
     */
    @Test
    void testGetEmployeeByUuid() {
        EmployeeService service = new EmployeeService();
        Employee employee = service.getAllEmployees().get(0);
        Employee found = service.getEmployeeByUuid(employee.getUuid());
        assertNotNull(found, "Should find the employee by UUID");
        assertEquals(employee.getFirstName(), found.getFirstName(), "Should retrieve the correct employee");
    }

    /**
     * Validates the employee creation process with valid data.
     * This test ensures we can create new employees and that they're
     * assigned a UUID and stored correctly.
     */
    @Test
    void testCreateEmployee() {
        EmployeeService service = new EmployeeService();
        Employee newEmp = new EmployeeImpl();
        newEmp.setFirstName("Charlie");
        newEmp.setLastName("Brown");
        newEmp.setJobTitle("Manager");

        Employee created = service.createEmployee(newEmp);
        assertNotNull(created, "Created employee should not be null");
        assertEquals("Charlie", created.getFirstName(), "First name should match");
        assertEquals("Brown", created.getLastName(), "Last name should match");
        assertNotNull(created.getUuid(), "UUID should be automatically assigned");
    }

    /**
     * Tests the service's handling of invalid employee data.
     * This is a defensive programming test to ensure we handle incomplete
     * or invalid employee information gracefully.
     */
    @Test
    void testCreateEmployeeWithMissingAttributes() {
        EmployeeService service = new EmployeeService();
        Employee invalidEmp = new EmployeeImpl();
        Employee created = service.createEmployee(invalidEmp);
        assertNull(created, "Should reject employee creation with missing required fields");
    }
}
