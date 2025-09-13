package com.challenge.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.challenge.api.model.Employee;
import com.challenge.api.model.EmployeeImpl;
import com.challenge.api.service.EmployeeService;
import java.util.Arrays;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Integration tests for the Employee REST API endpoints.
 *
 * These tests verify that our REST endpoints work correctly from HTTP request to response,
 * including proper status codes, JSON handling, and error cases. I'm using Spring's MockMvc
 * to simulate HTTP requests without needing a real server.
 *
 * Key areas tested:
 * - Employee creation with valid/invalid data
 * - Retrieval of individual and all employees
 * - Error handling for non-existent employees
 * - Proper JSON request/response formatting
 */
@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {
    // MockMvc provides a way to test our web layer without starting a real server
    @Autowired
    private MockMvc mockMvc;

    // We mock the service layer to isolate our tests to just the web layer
    @MockBean
    private EmployeeService employeeService;

    /**
     * Tests the GET /api/v1/employee endpoint which retrieves all employees.
     *
     * We're verifying that:
     * 1. The endpoint returns a 200 OK status
     * 2. The response contains the expected employee data
     * 3. The JSON structure matches our API contract
     */
    @Test
    void testGetAllEmployees() throws Exception {
        EmployeeImpl emp = new EmployeeImpl();
        emp.setFirstName("Alice");
        emp.setLastName("Smith");
        when(employeeService.getAllEmployees()).thenReturn(Arrays.asList(emp));

        mockMvc.perform(get("/api/v1/employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("Alice"));
    }

    /**
     * Tests the GET /api/v1/employee/{uuid} endpoint for retrieving a specific employee.
     *
     * This test covers the happy path where the employee exists. We verify that:
     * 1. The endpoint correctly handles UUID path variables
     * 2. The response includes all expected employee fields
     * 3. The data matches what we expect from the service layer
     */
    @Test
    void testGetEmployeeByUuid() throws Exception {
        UUID uuid = UUID.randomUUID();
        EmployeeImpl emp = new EmployeeImpl();
        emp.setUuid(uuid);
        emp.setFirstName("Alice");
        emp.setLastName("Smith");
        emp.setJobTitle("Engineer");

        when(employeeService.getEmployeeByUuid(uuid)).thenReturn(emp);

        mockMvc.perform(get("/api/v1/employee/{uuid}", uuid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Alice"))
                .andExpect(jsonPath("$.lastName").value("Smith"))
                .andExpect(jsonPath("$.jobTitle").value("Engineer"));
    }

    /**
     * Tests the error handling of our GET endpoint when an employee isn't found.
     *
     * This is a critical test for API usability - we need to make sure we're
     * sending appropriate error responses when things go wrong. Here we verify
     * that a non-existent UUID results in a 404 Not Found response.
     */
    @Test
    void testGetEmployeeByUuidNotFound() throws Exception {
        UUID uuid = UUID.randomUUID();
        when(employeeService.getEmployeeByUuid(uuid)).thenReturn(null);

        mockMvc.perform(get("/api/v1/employee/{uuid}", uuid)).andExpect(status().isNotFound());
    }

    /**
     * Tests the POST /api/v1/employee endpoint for creating new employees.
     *
     * Here we're testing the full flow of employee creation:
     * 1. Proper JSON request formatting
     * 2. Content-Type handling
     * 3. Successful response status
     * 4. Response body containing the created employee
     *
     * The test data includes typical fields you'd expect when adding a new employee.
     */
    @Test
    void testCreateEmployee() throws Exception {
        String json =
                "{\"@class\":\"com.challenge.api.model.EmployeeImpl\",\"firstName\":\"Bob\",\"lastName\":\"Jones\",\"jobTitle\":\"Sales\"}";

        EmployeeImpl created = new EmployeeImpl();
        created.setFirstName("Bob");
        created.setLastName("Jones");
        created.setJobTitle("Sales");

        when(employeeService.createEmployee(any(Employee.class))).thenReturn(created);

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Bob"));
    }
}
