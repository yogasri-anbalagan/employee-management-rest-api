package com.example.restservice.mapper;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.restservice.dto.CreateEmployeeRequest;
import com.example.restservice.dto.UpdateEmployeeRequest;
import com.example.restservice.dto.EmployeeResponse;
import com.example.restservice.model.Employee;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeMapperTest {

    private final EmployeeMapper mapper = new EmployeeMapper();

    @Test
    void testCreateRequestToEmployee() {

        CreateEmployeeRequest request =
            new CreateEmployeeRequest(
                "E001", "Yoga", "Sri",
                "yoga@example.com", "Software Engineer"
            );

        Employee employee = mapper.toEmployee(request);

        assertEquals("E001", employee.getEmployee_id());
        assertEquals("Yoga", employee.getFirst_name());
        assertEquals("Sri", employee.getLast_name());
        assertEquals("yoga@example.com", employee.getEmail());
        assertEquals("Software Engineer", employee.getTitle());
    }

    @Test
    void testUpdateRequestToEmployee() {

        UpdateEmployeeRequest request =
            new UpdateEmployeeRequest(
                "E001", "Yoga", "Sri",
                "yoga@example.com", "Senior Developer"
            );

        Employee employee = mapper.toEmployee(request);

        assertEquals("E001", employee.getEmployee_id());
        assertEquals("Yoga", employee.getFirst_name());
        assertEquals("Sri", employee.getLast_name());
        assertEquals("yoga@example.com", employee.getEmail());
        assertEquals("Senior Developer", employee.getTitle());
    }

    @Test
    void testEmployeeToResponse() {

        Employee employee = new Employee(
            "E001", "Yoga", "Sri",
            "yoga@example.com", "Software Engineer"
        );

        EmployeeResponse response = mapper.toResponse(employee);

        assertEquals("E001", response.employeeId());
        assertEquals("Yoga", response.firstName());
        assertEquals("Sri", response.lastName());
        assertEquals("yoga@example.com", response.email());
        assertEquals("Software Engineer", response.title());
    }

    @Test
    void testEmployeesToResponseList() {

        List<Employee> employees = List.of(
            new Employee(
                "E001", "Yoga", "Sri",
                "yoga@example.com", "Software Engineer"
            ),
            new Employee(
                "E002", "John", "Tan",
                "john@example.com", "Developer"
            )
        );

        var response = mapper.toResponseList(employees);

        assertEquals(2, response.employees().size());

        assertEquals("E001",
            response.employees().get(0).employeeId());

        assertEquals("E002",
            response.employees().get(1).employeeId());
    }

    @Test
    void testEmptyEmployeeList() {

        var response = mapper.toResponseList(List.of());

        assertTrue(response.employees().isEmpty());
    }

    @Test
    void testResponseListIsUnmodifiable() {

        Employee employee = new Employee(
            "E001", "Yoga", "Sri",
            "yoga@example.com", "Software Engineer"
        );

        var response = mapper.toResponseList(List.of(employee));

        assertThrows(
            UnsupportedOperationException.class,
            () -> response.employees().clear()
        );
    }
}