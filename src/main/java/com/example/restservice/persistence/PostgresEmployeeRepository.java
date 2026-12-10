package com.example.restservice.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import com.example.restservice.model.Employee;
import com.example.restservice.repository.EmployeeRepository;
import com.example.restservice.util.EmployeeIdNormalizer;

@Repository
@Profile("postgres")
public class PostgresEmployeeRepository implements EmployeeRepository {

    private final EmployeeJpaRepository database;

    public PostgresEmployeeRepository(EmployeeJpaRepository database) {
        this.database = database;
    }

    @Override
    public List<Employee> findAll() {
        return database.findAllInInsertionOrder().stream()
                .map(EmployeeEntity::toEmployee)
                .toList();
    }

    @Override
    public List<Employee> findPage(long offset, int size) {
        return database.findPageInInsertionOrder(offset, size).stream()
                .map(EmployeeEntity::toEmployee)
                .toList();
    }

    @Override
    public Optional<Employee> findById(String id) {
        String key = EmployeeIdNormalizer.normalize(id);
        if (key == null || key.isEmpty()) {
            return Optional.empty();
        }
        return database.findById(key).map(EmployeeEntity::toEmployee);
    }

    @Override
    public boolean add(Employee employee) {
        String key = EmployeeIdNormalizer.normalize(employee.getEmployee_id());
        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("Employee ID is required");
        }

        return database.insertIfAbsent(key, employee.getFirst_name(),
                employee.getLast_name(), employee.getEmail(), employee.getTitle()) == 1;
    }

    @Override
    public Optional<Employee> update(String id, Employee employee) {
        String key = EmployeeIdNormalizer.normalize(id);
        if (key == null || key.isEmpty()) {
            return Optional.empty();
        }

        int updated = database.updateExisting(key, employee.getFirst_name(),
                employee.getLast_name(), employee.getEmail(), employee.getTitle());

        if (updated == 0) {
            return Optional.empty();
        }

        return Optional.of(new Employee(key, employee.getFirst_name(),
                employee.getLast_name(), employee.getEmail(), employee.getTitle()));
    }

    @Override
    public boolean deleteById(String id) {
        String key = EmployeeIdNormalizer.normalize(id);
        return key != null && !key.isEmpty() && database.deleteExisting(key) == 1;
    }
}