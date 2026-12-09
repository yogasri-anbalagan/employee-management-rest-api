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

    public void addEmployee(Employee employee) {
        employees.getEmployees().add(employee);
    }

    public Optional<Employee> getEmployeeById(String id) {
        return employees.getEmployees()
                .stream()
                .filter(employee ->
                    id.equals(employee.getEmployee_id()))
                .findFirst();
    }
}