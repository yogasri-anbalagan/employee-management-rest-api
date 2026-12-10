package com.example.restservice;

import org.springframework.http.HttpStatus;
import com.example.restservice.model.Employee;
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

        if (!isValidEmployee(employee)) {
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

        if (!isValidEmployee(updatedEmployee)) {
            return ResponseEntity.badRequest().build();
        }

        String pathId = EmployeeIdNormalizer.normalize(id);

        String bodyId = EmployeeIdNormalizer.normalize(
            updatedEmployee.getEmployee_id()
        );

        if (!pathId.equals(bodyId)) {
            return ResponseEntity.badRequest().build();
        }

        return employeeManager.updateEmployee(pathId, updatedEmployee)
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

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private boolean isValidEmployee(Employee employee) {
        return !isBlank(employee.getEmployee_id())
            && !isBlank(employee.getFirst_name())
            && !isBlank(employee.getLast_name())
            && !isBlank(employee.getEmail())
            && !isBlank(employee.getTitle());
    }
}