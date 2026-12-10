package com.example.restservice.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.example.restservice.dto.CreateEmployeeRequest;
import com.example.restservice.dto.UpdateEmployeeRequest;
import com.example.restservice.dto.EmployeeResponse;
import com.example.restservice.dto.EmployeesResponse;
import com.example.restservice.model.Employee;

@Component
public class EmployeeMapper {

    public Employee toEmployee(CreateEmployeeRequest request) {

        return new Employee(
            request.employeeId(),
            request.firstName(),
            request.lastName(),
            request.email(),
            request.title()
        );
    }

    public Employee toEmployee(UpdateEmployeeRequest request) {

        return new Employee(
            request.employeeId(),
            request.firstName(),
            request.lastName(),
            request.email(),
            request.title()
        );
    }

    public EmployeeResponse toResponse(Employee employee) {

        return new EmployeeResponse(
            employee.getEmployee_id(),
            employee.getFirst_name(),
            employee.getLast_name(),
            employee.getEmail(),
            employee.getTitle()
        );
    }

    public EmployeesResponse toResponseList(
            List<Employee> employees) {

        List<EmployeeResponse> responses = employees.stream()
                .map(this::toResponse)
                .toList();

        return new EmployeesResponse(responses);
    }
}