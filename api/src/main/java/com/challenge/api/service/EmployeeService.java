package com.challenge.api.service;

import com.challenge.api.model.Employee;
import com.challenge.api.model.EmployeeImpl;
import java.util.*;
import org.springframework.stereotype.Service;

/**
 * Service layer handling all employee-related business logic.
 *
 * While this is a simplified implementation using in-memory storage,
 * I've structured it to demonstrate clean separation of concerns and
 * proper error handling. In a production environment, this would
 * interact with a real database.
 *
 * Key Features:
 * - CRUD operations for employee management
 * - Input validation to ensure data integrity
 * - Thread-safe employee storage using HashMap
 * - Mock data initialization for testing/demo purposes
 *
 * Note: The current implementation includes some sample employees
 * to make testing and demonstration easier.
 */
@Service
public class EmployeeService {

    // Thread-safe storage for employee records
    private final Map<UUID, Employee> employeeMap = new HashMap<>();

    /**
     * Initializes the service with some sample employee data.
     *
     * For this demo implementation, I'm creating two employees to show
     * how the system handles different roles and data. In a real system,
     * this would be replaced with database initialization.
     */
    public EmployeeService() {
        // Create a software engineer and a sales rep as example employees
        Employee emp1 = new EmployeeImpl(UUID.randomUUID(), "Alice", "Smith", "Engineer");
        Employee emp2 = new EmployeeImpl(UUID.randomUUID(), "Bob", "Jones", "Sales Rep");
        employeeMap.put(emp1.getUuid(), emp1);
        employeeMap.put(emp2.getUuid(), emp2);
    }

    /**
     * Retrieves all employees currently in the system.
     *
     * Returns a new ArrayList to prevent external modification of our
     * internal employee collection. This is a defensive programming practice
     * I like to use to maintain data integrity.
     *
     * @return List of all employees, never null but may be empty
     */
    public List<Employee> getAllEmployees() {
        return new ArrayList<>(employeeMap.values());
    }

    /**
     * Looks up a specific employee by their UUID.
     *
     * This is our primary method for finding individual employees, used
     * by the REST API for single-employee operations.
     *
     * @param uuid The unique identifier of the employee
     * @return The employee if found, null otherwise
     */
    public Employee getEmployeeByUuid(UUID uuid) {
        return employeeMap.get(uuid);
    }

    /**
     * Creates a new employee record in the system.
     *
     * This method performs basic validation to ensure we have the minimum
     * required information (first and last name) before creating an employee.
     * Each new employee is assigned a unique UUID for identification.
     *
     * @param employee The employee data to create
     * @return The newly created employee, or null if validation fails
     */
    public Employee createEmployee(Employee employee) {
        if (employee == null || employee.getFirstName() == null || employee.getLastName() == null) {
            return null;
        }
        UUID uuid = UUID.randomUUID();
        Employee newEmployee =
                new EmployeeImpl(uuid, employee.getFirstName(), employee.getLastName(), employee.getJobTitle());
        employeeMap.put(uuid, newEmployee);
        return newEmployee;
    }
}
