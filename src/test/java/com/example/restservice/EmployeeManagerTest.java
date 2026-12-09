package com.example.restservice;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EmployeeManagerTest {

    private final EmployeeManager employeeManager =
        new EmployeeManager();

    @Test
    void testGetAllEmployees() {

        // Act
        Employees result = employeeManager.getAllEmployees();

        // Assert
        assertNotNull(result);
        assertEquals(4, result.getEmployees().size());
    }

    @Test
    void testAddEmployee() {

        // Arrange
        Employee newEmployee = new Employee(
            "E005",
            "David",
            "Wong",
            "david@example.com",
            "Software Architect"
        );

        // Act
        employeeManager.addEmployee(newEmployee);

        // Assert
        Employees result = employeeManager.getAllEmployees();

        assertEquals(5, result.getEmployees().size());

        assertEquals(
            "E005",
            result.getEmployees().get(4).getEmployee_id()
        );
    }

    @Test
    void testGetEmployeeByIdFound() {

        // Arrange
        String id = "E001";

        // Act
        var result = employeeManager.getEmployeeById(id);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("E001", result.get().getEmployee_id());
        assertEquals("Yoga", result.get().getFirst_name());
    }

    @Test
    void testGetEmployeeByIdNotFound() {

        // Arrange
        String id = "E999";

        // Act
        var result = employeeManager.getEmployeeById(id);

        // Assert
        assertTrue(result.isEmpty());
    }
}