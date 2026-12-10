package com.example.restservice.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

public record EmployeesResponse(

    @JsonProperty("Employees")
    List<EmployeeResponse> employees

) {
    public EmployeesResponse {
        employees = List.copyOf(employees);
    }
}