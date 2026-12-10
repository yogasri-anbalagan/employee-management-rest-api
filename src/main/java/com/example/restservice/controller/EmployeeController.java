package com.example.restservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.restservice.dto.CreateEmployeeRequest;
import com.example.restservice.dto.UpdateEmployeeRequest;
import com.example.restservice.dto.EmployeeResponse;
import com.example.restservice.dto.EmployeesResponse;
import com.example.restservice.service.EmployeeService;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Operation(
        summary = "List all employees",
        description = "Omit both parameters to list all employees, or supply both. "
        + "Pages start at 0. For example, page=1&size=2 returns the third and fourth employees.",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Employee list retrieved",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = EmployeesResponse.class)
                )
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Pagination requires both a non-negative integer page and a positive integer size."
            )
        }
    )

    @GetMapping
    public ResponseEntity<EmployeesResponse> getAllEmployees(
            @RequestParam(name = "page", required = false) Integer page,
            @RequestParam(name = "size", required = false) Integer size) {
        return ResponseEntity.ok(employeeService.getAllEmployees(page, size));
    }

    @Operation(
        summary = "Find an employee by ID",
        description = "Employee IDs are trimmed and converted to uppercase before lookup.",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Employee found",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = EmployeeResponse.class)
                )
            ),
            @ApiResponse(
                responseCode = "404",
                description = "No employee found with this ID",
                content = @Content
            )
        }
    )

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> getEmployeeById(
            @PathVariable("id") String id) {

        return ResponseEntity.of(
            employeeService.getEmployeeById(id)
        );
    }

    @Operation(
        summary = "Create an employee",
        description = "All five fields are required. Employee IDs are trimmed and "
            + "converted to uppercase before the uniqueness check.",
        responses = {
            @ApiResponse(
                responseCode = "201",
                description = "Employee created",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = EmployeeResponse.class)
                )
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Invalid employee data or malformed JSON"
            ),
            @ApiResponse(
                responseCode = "409",
                description = "An employee with this ID already exists",
                content = @Content
            )
        }
    )

    @PostMapping
    public ResponseEntity<EmployeeResponse> createEmployee(
            @RequestBody CreateEmployeeRequest request) {

        var result = employeeService.createEmployee(request);

        if (result.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .build();
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(result.get());
    }

    @Operation(
        summary = "Update an employee",
        description = "Provide all five employee fields. The employee ID cannot be changed. "
            + "The body ID must match the path ID after trimming and conversion to uppercase.",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Employee updated",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = EmployeeResponse.class)
                )
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Invalid employee data, mismatched IDs, or malformed JSON"
            ),
            @ApiResponse(
                responseCode = "404",
                description = "No employee found with this ID",
                content = @Content
            )
        }
    )

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponse> updateEmployee(
            @PathVariable("id") String id,
            @RequestBody UpdateEmployeeRequest request) {

        return ResponseEntity.of(
            employeeService.updateEmployee(id, request)
        );
    }

    @Operation(
        summary = "Delete an employee by ID",
        responses = {
            @ApiResponse(
                responseCode = "204",
                description = "Employee deleted",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "404",
                description = "No employee found with this ID",
                content = @Content
            )
        }
    )

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(
            @PathVariable("id") String id) {

        boolean deleted = employeeService.deleteEmployee(id);

        if (deleted) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Void> handleInvalidRequest(
            IllegalArgumentException exception) {

        return ResponseEntity.badRequest().build();
    }
}