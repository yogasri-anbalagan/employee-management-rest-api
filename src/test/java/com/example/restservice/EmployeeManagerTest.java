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

    @Test
    void testUpdateEmployeeSuccessfully() {

        // Arrange
        Employee updatedEmployee = new Employee(
            "E001", "Yoga", "Sri",
            "yoga@example.com", "Senior Software Engineer"
        );

        // Act
        var result = employeeManager.updateEmployee(
            "E001", updatedEmployee
        );

        // Assert
        assertTrue(result.isPresent());
        assertEquals("E001", result.get().getEmployee_id());
        assertEquals("Senior Software Engineer",
            result.get().getTitle());

        assertEquals(4, employeeManager.getAllEmployees()
            .getEmployees().size());
    }

    @Test
    void testUpdateEmployeeNotFound() {

        Employee updatedEmployee = new Employee(
            "E999", "David", "Wong",
            "david@example.com", "Developer"
        );

        var result = employeeManager.updateEmployee(
            "E999", updatedEmployee
        );

        assertTrue(result.isEmpty());
        assertEquals(4, employeeManager.getAllEmployees()
            .getEmployees().size());
    }

    @Test
    void testUpdateEmployeeIdempotency() {

        Employee updatedEmployee = new Employee(
            "E001", "Yoga", "Sri",
            "yoga@example.com", "Senior Software Engineer"
        );

        employeeManager.updateEmployee("E001", updatedEmployee);
        employeeManager.updateEmployee("E001", updatedEmployee);

        Employee result = employeeManager
            .getEmployeeById("E001")
            .orElseThrow();

        assertEquals("Senior Software Engineer", result.getTitle());

        assertEquals(4, employeeManager.getAllEmployees()
            .getEmployees().size());
    }

    @Test
    void testDeleteEmployeeSuccessfully() {

        // Arrange
        String id = "E001";

        // Act
        boolean result = employeeManager.deleteEmployee(id);

        // Assert
        assertTrue(result);
        assertTrue(employeeManager.getEmployeeById(id).isEmpty());
        assertEquals(3, employeeManager.getAllEmployees()
            .getEmployees().size());
    }

    @Test
    void testDeleteEmployeeNotFound() {

        boolean result = employeeManager.deleteEmployee("E999");

        assertFalse(result);
        assertEquals(4, employeeManager.getAllEmployees()
            .getEmployees().size());
    }

    @Test
    void testDeletePreservesOtherEmployees() {

        employeeManager.deleteEmployee("E001");

        assertTrue(employeeManager.getEmployeeById("E002")
            .isPresent());

        assertTrue(employeeManager.getEmployeeById("E003")
            .isPresent());

        assertTrue(employeeManager.getEmployeeById("E004")
            .isPresent());
    }

    @Test
    void testDuplicateEmployeeId() {

        Employee duplicateEmployee = new Employee(
            "E001", "David", "Wong",
            "david@example.com", "Developer"
        );

        boolean result = employeeManager.addEmployee(duplicateEmployee);

        assertFalse(result);

        assertEquals(4, employeeManager.getAllEmployees()
            .getEmployees().size());
    }

    @Test
    void testUniqueEmployeeId() {

        Employee newEmployee = new Employee(
            "E005", "David", "Wong",
            "david@example.com", "Developer"
        );

        boolean result = employeeManager.addEmployee(newEmployee);

        assertTrue(result);

        assertEquals(5, employeeManager.getAllEmployees()
            .getEmployees().size());
    }

    @Test
    void testDuplicateDoesNotOverwriteEmployee() {

        Employee duplicateEmployee = new Employee(
            "E001", "David", "Wong",
            "david@example.com", "Developer"
        );

        employeeManager.addEmployee(duplicateEmployee);

        Employee originalEmployee = employeeManager
            .getEmployeeById("E001")
            .orElseThrow();

        assertEquals("Yoga", originalEmployee.getFirst_name());
        assertEquals("Sri", originalEmployee.getLast_name());
        assertEquals("yoga@example.com", originalEmployee.getEmail());
    }
}