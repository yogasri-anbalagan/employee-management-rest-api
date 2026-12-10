package com.example.restservice.service;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.restservice.dto.CreateEmployeeRequest;
import com.example.restservice.dto.UpdateEmployeeRequest;
import com.example.restservice.mapper.EmployeeMapper;
import com.example.restservice.model.Employee;
import com.example.restservice.repository.EmployeeRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Spy
    private EmployeeMapper employeeMapper = new EmployeeMapper();

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void testGetAllEmployees() {

        // Arrange
        Employee employee = new Employee(
            "E001", "Yoga", "Sri",
            "yoga@example.com", "Software Engineer"
        );

        when(employeeRepository.findAll())
            .thenReturn(List.of(employee));

        // Act
        var result = employeeService.getAllEmployees();

        // Assert
        assertEquals(1, result.employees().size());
        assertEquals("E001",
            result.employees().get(0).employeeId());

        verify(employeeRepository).findAll();
    }

    @Test
    void testGetEmployeeByIdFound() {

        Employee employee = new Employee(
            "E001", "Yoga", "Sri",
            "yoga@example.com", "Software Engineer"
        );

        when(employeeRepository.findById("E001"))
            .thenReturn(Optional.of(employee));

        var result = employeeService.getEmployeeById("E001");

        assertTrue(result.isPresent());
        assertEquals("Yoga", result.get().firstName());

        verify(employeeRepository).findById("E001");
    }

    @Test
    void testGetEmployeeByIdNotFound() {

        when(employeeRepository.findById("E999"))
            .thenReturn(Optional.empty());

        var result = employeeService.getEmployeeById("E999");

        assertTrue(result.isEmpty());

        verify(employeeRepository).findById("E999");
    }

    @Test
    void testCreateEmployeeSuccessfully() {

        CreateEmployeeRequest request =
            new CreateEmployeeRequest(
                "E005", "David", "Wong",
                "david@example.com", "Developer"
            );

        when(employeeRepository.add(any(Employee.class)))
            .thenReturn(true);

        var result = employeeService.createEmployee(request);

        assertTrue(result.isPresent());
        assertEquals("E005", result.get().employeeId());
        assertEquals("David", result.get().firstName());

        verify(employeeRepository).add(any(Employee.class));
    }

    @Test
    void testCreateDuplicateEmployee() {

        CreateEmployeeRequest request =
            new CreateEmployeeRequest(
                "E001", "David", "Wong",
                "david@example.com", "Developer"
            );

        when(employeeRepository.add(any(Employee.class)))
            .thenReturn(false);

        var result = employeeService.createEmployee(request);

        assertTrue(result.isEmpty());

        verify(employeeRepository).add(any(Employee.class));
    }

    @Test
    void testCreateEmployeeWithInvalidData() {

        CreateEmployeeRequest request =
            new CreateEmployeeRequest(
                "E005", "", "Wong",
                "david@example.com", "Developer"
            );

        assertThrows(
            IllegalArgumentException.class,
            () -> employeeService.createEmployee(request)
        );

        verifyNoInteractions(employeeRepository);
    }

    @Test
    void testUpdateEmployeeIdMismatch() {

        UpdateEmployeeRequest request =
            new UpdateEmployeeRequest(
                "E002", "Yoga", "Sri",
                "yoga@example.com", "Developer"
            );

        assertThrows(
            IllegalArgumentException.class,
            () -> employeeService.updateEmployee("E001", request)
        );

        verifyNoInteractions(employeeRepository);
    }

    @Test
    void testDeleteEmployeeSuccessfully() {

        when(employeeRepository.deleteById("E001"))
            .thenReturn(true);

        boolean result = employeeService.deleteEmployee("E001");

        assertTrue(result);

        verify(employeeRepository).deleteById("E001");
    }
}