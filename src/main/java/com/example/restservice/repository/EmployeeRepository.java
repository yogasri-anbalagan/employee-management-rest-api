package com.example.restservice.repository;

import java.util.List;
import java.util.Optional;

import com.example.restservice.model.Employee;

public interface EmployeeRepository {

    List<Employee> findAll();

    List<Employee> findPage(long offset, int size);

    Optional<Employee> findById(String id);

    boolean add(Employee employee);

    Optional<Employee> update(String id, Employee employee);

    boolean deleteById(String id);
}