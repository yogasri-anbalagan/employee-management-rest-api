package com.example.restservice;

import java.util.Optional;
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

    public Employees getAllEmployees() {
        return employees;
    }

    public synchronized boolean addEmployee(Employee employee) {

        if (getEmployeeById(employee.getEmployee_id()).isPresent()) {
            return false;
        }

        employees.getEmployees().add(employee);

        return true;
    }

    public Optional<Employee> getEmployeeById(String id) {
        return employees.getEmployees()
                .stream()
                .filter(employee ->
                    id.equals(employee.getEmployee_id()))
                .findFirst();
    }

    public Optional<Employee> updateEmployee(
            String id, Employee updatedEmployee) {

        Optional<Employee> existingEmployee = getEmployeeById(id);

        if (existingEmployee.isEmpty()) {
            return Optional.empty();
        }

        Employee employee = existingEmployee.get();

        employee.setFirst_name(updatedEmployee.getFirst_name());
        employee.setLast_name(updatedEmployee.getLast_name());
        employee.setEmail(updatedEmployee.getEmail());
        employee.setTitle(updatedEmployee.getTitle());

        return Optional.of(employee);
    }

    public boolean deleteEmployee(String id) {
        return employees.getEmployees()
                .removeIf(employee ->
                    id.equals(employee.getEmployee_id()));
    }
}