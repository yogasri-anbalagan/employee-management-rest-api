package com.example.restservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CreateEmployeeRequest(

    @JsonProperty("employee_id")
    String employeeId,

    @JsonProperty("first_name")
    String firstName,

    @JsonProperty("last_name")
    String lastName,

    String email,

    String title

) {
}