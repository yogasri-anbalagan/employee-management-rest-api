package com.example.restservice.repository;

import com.example.restservice.model.Employee;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeRepositoryTest {

    private EmployeeRepository repository;

    @BeforeEach
    void setup() {
        repository = new InMemoryEmployeeRepository();
    }

    @Test
    void testFindAllEmployees() {

        List<Employee> employees = repository.findAll();

        assertEquals(4, employees.size());
    }

    @Test
    void testFindEmployeeById() {

        Employee employee = repository.findById("E001")
                .orElseThrow();

        assertEquals("Yoga", employee.getFirst_name());
        assertEquals("Sri", employee.getLast_name());
    }

    @Test
    void testFindNonExistentEmployee() {

        assertTrue(repository.findById("E999").isEmpty());
    }

    @Test
    void testAddEmployee() {

        Employee employee = new Employee(
            "E005", "David", "Wong",
            "david@example.com", "Developer"
        );

        assertTrue(repository.add(employee));
        assertEquals(5, repository.findAll().size());
        assertTrue(repository.findById("E005").isPresent());
    }

    @Test
    void testDuplicateEmployeeId() {

        Employee employee = new Employee(
            "E001", "David", "Wong",
            "david@example.com", "Developer"
        );

        assertFalse(repository.add(employee));
        assertEquals(4, repository.findAll().size());

        assertEquals("Yoga", repository.findById("E001")
                .orElseThrow().getFirst_name());
    }

    @Test
    void testUpdateEmployee() {

        Employee employee = new Employee(
            "E001", "Yoga", "Sri",
            "yoga@example.com", "Senior Developer"
        );

        var result = repository.update("E001", employee);

        assertTrue(result.isPresent());

        assertEquals("Senior Developer",
            repository.findById("E001")
                .orElseThrow().getTitle());

        assertEquals(4, repository.findAll().size());
    }

    @Test
    void testUpdateNonExistentEmployee() {

        Employee employee = new Employee(
            "E999", "David", "Wong",
            "david@example.com", "Developer"
        );

        assertTrue(repository.update("E999", employee).isEmpty());
        assertEquals(4, repository.findAll().size());
    }

    @Test
    void testDeleteEmployee() {

        assertTrue(repository.deleteById("E001"));
        assertTrue(repository.findById("E001").isEmpty());
        assertEquals(3, repository.findAll().size());
    }

    @Test
    void testDeleteNonExistentEmployee() {

        assertFalse(repository.deleteById("E999"));
        assertEquals(4, repository.findAll().size());
    }

    @Test
    void testEmployeeIdNormalization() {

        assertTrue(repository.findById(" e001 ").isPresent());

        assertEquals("E001", repository.findById("e001")
                .orElseThrow().getEmployee_id());
    }

    @Test
    void testDefensiveCopy() {

        Employee employee = repository.findById("E001")
                .orElseThrow();

        employee.setTitle("CEO");

        Employee original = repository.findById("E001")
                .orElseThrow();

        assertEquals("Software Engineer", original.getTitle());
    }

    @Test
    void testInsertionOrderPreserved() {

        List<String> ids = repository.findAll()
                .stream()
                .map(Employee::getEmployee_id)
                .toList();

        assertEquals(
            List.of("E001", "E002", "E003", "E004"),
            ids
        );
    }
}