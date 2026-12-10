package com.example.restservice.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.context.annotation.Profile;
import com.example.restservice.model.Employee;
import com.example.restservice.util.EmployeeIdNormalizer;

@Repository
@Profile("!postgres")
public class InMemoryEmployeeRepository implements EmployeeRepository {
    
    private final Map<String, Employee> employees =
        new LinkedHashMap<>();

    public InMemoryEmployeeRepository() {

        add(new Employee(
            "E001", "Yoga", "Sri",
            "yoga@example.com", "Software Engineer"
        ));

        add(new Employee(
            "E002", "John", "Tan",
            "john@example.com", "Backend Developer"
        ));

        add(new Employee(
            "E003", "Sarah", "Lim",
            "sarah@example.com", "Business Analyst"
        ));

        add(new Employee(
            "E004", "Adam", "Lee",
            "adam@example.com", "Project Manager"
        ));
    }

    @Override
    public synchronized List<Employee> findAll() {

        return employees.values()
                .stream()
                .map(this::copyEmployee)
                .toList();
    }

    @Override
    public synchronized List<Employee> findPage(long offset, int size) {
        return employees.values().stream()
                .skip(offset)
                .limit(size)
                .map(this::copyEmployee)
                .toList();
    }

    @Override
    public synchronized Optional<Employee> findById(String id) {

        String normalizedId = EmployeeIdNormalizer.normalize(id);

        return Optional.ofNullable(employees.get(normalizedId))
                .map(this::copyEmployee);
    }

    @Override
    public synchronized boolean add(Employee employee) {

        String id = EmployeeIdNormalizer.normalize(
            employee.getEmployee_id()
        );

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                "Employee ID is required"
            );
        }

        Employee storedEmployee = copyEmployee(employee);
        storedEmployee.setEmployee_id(id);

        return employees.putIfAbsent(id, storedEmployee) == null;
    }

    @Override
    public synchronized Optional<Employee> update(
            String id, Employee employee) {

        String normalizedId = EmployeeIdNormalizer.normalize(id);

        if (!employees.containsKey(normalizedId)) {
            return Optional.empty();
        }

        Employee updatedEmployee = copyEmployee(employee);
        updatedEmployee.setEmployee_id(normalizedId);

        employees.put(normalizedId, updatedEmployee);

        return Optional.of(copyEmployee(updatedEmployee));
    }

    @Override
    public synchronized boolean deleteById(String id) {

        String normalizedId = EmployeeIdNormalizer.normalize(id);

        return employees.remove(normalizedId) != null;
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