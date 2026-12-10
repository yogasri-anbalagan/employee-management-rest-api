package com.example.restservice;

import org.junit.jupiter.api.Test;
import com.example.restservice.model.Employee;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;
import java.util.List;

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

    @Test
    void testEmployeeIdNormalization() {

        Employee employee = new Employee(
            " e005 ", "David", "Wong",
            "david@example.com", "Developer"
        );

        employeeManager.addEmployee(employee);

        Employee result = employeeManager
            .getEmployeeById("E005")
            .orElseThrow();

        assertEquals("E005", result.getEmployee_id());
    }

    @Test
    void testDuplicateEmployeeIdWithDifferentCase() {

        Employee employee = new Employee(
            "e001", "David", "Wong",
            "david@example.com", "Developer"
        );

        boolean result = employeeManager.addEmployee(employee);

        assertFalse(result);

        assertEquals(4, employeeManager.getAllEmployees()
            .getEmployees().size());
    }

    @Test
    void testEmployeeCollectionDefensiveCopy() {

        Employees retrievedEmployees =
            employeeManager.getAllEmployees();

        retrievedEmployees.getEmployees().clear();

        assertEquals(4, employeeManager.getAllEmployees()
            .getEmployees().size());
    }

    @Test
    void testEmployeeObjectDefensiveCopy() {

        Employee employee = employeeManager
            .getEmployeeById("E001")
            .orElseThrow();

        employee.setTitle("CEO");

        Employee originalEmployee = employeeManager
            .getEmployeeById("E001")
            .orElseThrow();

        assertEquals("Software Engineer",
            originalEmployee.getTitle());
    }

    @Test
    void testEmployeeDefensiveCopyAfterInsertion() {

        Employee employee = new Employee(
            "E005", "David", "Wong",
            "david@example.com", "Developer"
        );

        employeeManager.addEmployee(employee);

        employee.setFirst_name("Modified");

        Employee storedEmployee = employeeManager
            .getEmployeeById("E005")
            .orElseThrow();

        assertEquals("David", storedEmployee.getFirst_name());
    }

    @Test
    void testConcurrentDuplicateEmployeeInsertion()
            throws Exception {

        int threadCount = 10;

        CountDownLatch startSignal = new CountDownLatch(1);

        List<Future<Boolean>> results = new ArrayList<>();

        try (ExecutorService executor =
                Executors.newFixedThreadPool(threadCount)) {

            for (int i = 0; i < threadCount; i++) {

                results.add(executor.submit(() -> {

                    startSignal.await();

                    Employee employee = new Employee(
                        "E005", "David", "Wong",
                        "david@example.com", "Developer"
                    );

                    return employeeManager.addEmployee(employee);
                }));
            }

            startSignal.countDown();

            int successCount = 0;

            for (Future<Boolean> result : results) {

                if (result.get(5, TimeUnit.SECONDS)) {
                    successCount++;
                }
            }

            assertEquals(1, successCount);

            assertEquals(5, employeeManager.getAllEmployees()
                .getEmployees().size());
        }
    }
}