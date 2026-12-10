package com.example.restservice.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.restservice.util.EmployeeIdNormalizer;
import com.example.restservice.dto.CreateEmployeeRequest;
import com.example.restservice.dto.UpdateEmployeeRequest;
import com.example.restservice.dto.EmployeeResponse;
import com.example.restservice.dto.EmployeesResponse;
import com.example.restservice.mapper.EmployeeMapper;
import com.example.restservice.model.Employee;
import com.example.restservice.repository.EmployeeRepository;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            EmployeeMapper employeeMapper) {

        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
    }

    public EmployeesResponse getAllEmployees() {

        return employeeMapper.toResponseList(
            employeeRepository.findAll()
        );
    }

    public EmployeesResponse getAllEmployees(Integer page, Integer size) {
        if (page == null && size == null) {
            return getAllEmployees();
        }

        if (page == null || size == null || page < 0 || size < 1) {
            throw new IllegalArgumentException(
                    "Provide both page and size. Page must be zero or greater and size must be positive."
            );
        }

        long offset = (long) page * size;
        return employeeMapper.toResponseList(employeeRepository.findPage(offset, size));
    }

    public Optional<EmployeeResponse> getEmployeeById(String id) {

        String normalizedId = EmployeeIdNormalizer.normalize(id);

        return employeeRepository.findById(normalizedId)
                .map(employeeMapper::toResponse);
    }

    public Optional<EmployeeResponse> createEmployee(
            CreateEmployeeRequest request) {

        Employee employee = employeeMapper.toEmployee(request);

        validateEmployee(employee);

        String normalizedId = EmployeeIdNormalizer.normalize(
            employee.getEmployee_id()
        );

        employee.setEmployee_id(normalizedId);

        boolean added = employeeRepository.add(employee);

        if (!added) {
            return Optional.empty();
        }

        return Optional.of(employeeMapper.toResponse(employee));
    }

    public Optional<EmployeeResponse> updateEmployee(
            String id, UpdateEmployeeRequest request) {

        Employee employee = employeeMapper.toEmployee(request);

        validateEmployee(employee);

        String pathId = EmployeeIdNormalizer.normalize(id);

        String bodyId = EmployeeIdNormalizer.normalize(
            employee.getEmployee_id()
        );

        if (!bodyId.equals(pathId)) {
            throw new IllegalArgumentException(
                "Employee ID cannot be changed"
            );
        }

        employee.setEmployee_id(pathId);

        return employeeRepository.update(pathId, employee)
                .map(employeeMapper::toResponse);
    }

    public boolean deleteEmployee(String id) {

        String normalizedId = EmployeeIdNormalizer.normalize(id);

        return employeeRepository.deleteById(normalizedId);
    }

    private void validateEmployee(Employee employee) {

        if (isBlank(employee.getEmployee_id()) ||
            isBlank(employee.getFirst_name()) ||
            isBlank(employee.getLast_name()) ||
            isBlank(employee.getEmail()) ||
            isBlank(employee.getTitle())) {

            throw new IllegalArgumentException(
                "All employee fields are required"
            );
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}