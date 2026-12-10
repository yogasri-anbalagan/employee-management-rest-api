package com.example.restservice;

import java.util.ArrayList;
import java.util.List;
import com.example.restservice.model.Employee;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Employees {

    private List<Employee> employees = new ArrayList<>();

    @JsonProperty("Employees")
    public List<Employee> getEmployees() {
        return employees;
    }

    public void setEmployees(List<Employee> employees) {
        this.employees = employees;
    }
}