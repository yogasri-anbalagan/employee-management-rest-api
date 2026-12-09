package com.example.restservice;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EmployeeController {

    private final EmployeeManager employeeManager;

    public EmployeeController(EmployeeManager employeeManager) {
        this.employeeManager = employeeManager;
    }

    @GetMapping("/employees")
    public Employees getEmployees() {
        return employeeManager.getAllEmployees();
    }

    @PostMapping("/employees")
    public ResponseEntity<Employee> addEmployee(
            @RequestBody Employee employee) {

        if (employee.getEmployee_id() == null ||
            employee.getEmployee_id().isBlank()) {

            return ResponseEntity.badRequest().build();
        }

        boolean added = employeeManager.addEmployee(employee);

        if (!added) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .build();
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(employee);
    }

    @GetMapping("/employees/{id}")
    public ResponseEntity<Employee> getEmployeeById(
            @PathVariable("id") String id) {

        return employeeManager.getEmployeeById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/employees/{id}")
    public ResponseEntity<Employee> updateEmployee(
            @PathVariable("id") String id,
            @RequestBody Employee updatedEmployee) {

        if (!id.equals(updatedEmployee.getEmployee_id())) {
            return ResponseEntity.badRequest().build();
        }

        if (updatedEmployee.getFirst_name() == null ||
            updatedEmployee.getFirst_name().isBlank() ||
            updatedEmployee.getLast_name() == null ||
            updatedEmployee.getLast_name().isBlank() ||
            updatedEmployee.getEmail() == null ||
            updatedEmployee.getEmail().isBlank() ||
            updatedEmployee.getTitle() == null ||
            updatedEmployee.getTitle().isBlank()) {

            return ResponseEntity.badRequest().build();
        }

        return employeeManager.updateEmployee(id, updatedEmployee)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/employees/{id}")
    public ResponseEntity<Void> deleteEmployee(
            @PathVariable("id") String id) {

        boolean deleted = employeeManager.deleteEmployee(id);

        if (deleted) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}