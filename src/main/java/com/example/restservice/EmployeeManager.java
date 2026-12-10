package com.example.restservice;

import java.util.Optional;
import com.example.restservice.model.Employee;
import org.springframework.stereotype.Component;

@Component
public class EmployeeManager {

    private final Employees employees = new Employees();

    public EmployeeManager() {

        employees.getEmployees().add(
            new Employee("E001", "Yoga", "Sri",
                "yoga@example.com", "Software Engineer")
        );

        employees.getEmployees().add(
            new Employee("E002", "John", "Tan",
                "john@example.com", "Backend Developer")
        );

        employees.getEmployees().add(
            new Employee("E003", "Sarah", "Lim",
                "sarah@example.com", "Business Analyst")
        );

        employees.getEmployees().add(
            new Employee("E004", "Adam", "Lee",
                "adam@example.com", "Project Manager")
        );
    }

    public synchronized Employees getAllEmployees() {

        Employees result = new Employees();

        for (Employee employee : employees.getEmployees()) {
            result.getEmployees().add(copyEmployee(employee));
        }

        return result;
    }

    public synchronized boolean addEmployee(Employee employee) {

        String normalizedId = EmployeeIdNormalizer.normalize(
            employee.getEmployee_id()
        );

        if (normalizedId == null || normalizedId.isBlank()) {
            throw new IllegalArgumentException(
                "Employee ID is required"
            );
        }

        if (findEmployee(normalizedId).isPresent()) {
            return false;
        }

        employee.setEmployee_id(normalizedId);

        employees.getEmployees().add(copyEmployee(employee));

        return true;
    }

    public synchronized Optional<Employee> getEmployeeById(
            String id) {

        String normalizedId = EmployeeIdNormalizer.normalize(id);

        if (normalizedId == null || normalizedId.isBlank()) {
            return Optional.empty();
        }

        return findEmployee(normalizedId)
                .map(this::copyEmployee);
    }

    public synchronized Optional<Employee> updateEmployee(
            String id, Employee updatedEmployee) {

        String normalizedId = EmployeeIdNormalizer.normalize(id);

        if (normalizedId == null || normalizedId.isBlank()) {
            return Optional.empty();
        }

        Optional<Employee> existingEmployee =
            findEmployee(normalizedId);

        if (existingEmployee.isEmpty()) {
            return Optional.empty();
        }

        Employee employee = existingEmployee.get();

        employee.setFirst_name(updatedEmployee.getFirst_name());
        employee.setLast_name(updatedEmployee.getLast_name());
        employee.setEmail(updatedEmployee.getEmail());
        employee.setTitle(updatedEmployee.getTitle());

        return Optional.of(copyEmployee(employee));
    }

    public synchronized boolean deleteEmployee(String id) {

        String normalizedId = EmployeeIdNormalizer.normalize(id);

        if (normalizedId == null || normalizedId.isBlank()) {
            return false;
        }

        return employees.getEmployees()
                .removeIf(employee ->
                    normalizedId.equals(employee.getEmployee_id()));
    }

    private Optional<Employee> findEmployee(String normalizedId) {

        return employees.getEmployees()
                .stream()
                .filter(employee ->
                    normalizedId.equals(employee.getEmployee_id()))
                .findFirst();
    }

    private Employee copyEmployee(Employee employee) {

        return new Employee(
            employee.getEmployee_id(),
            employee.getFirst_name(),
            employee.getLast_name(),
            employee.getEmail(),
            employee.getTitle()
        );
    }
}