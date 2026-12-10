package com.example.restservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:tc:postgresql:17:///employee_test",
    "spring.datasource.driver-class-name=org.testcontainers.jdbc.ContainerDatabaseDriver",
    "spring.datasource.username=test",
    "spring.datasource.password=test"
})
@ActiveProfiles("postgres")
class PostgresEmployeeIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Test
    void duplicateIdReturnsConflictAndPreservesOriginalEmployee() throws Exception {
        MockMvc api = MockMvcBuilders.webAppContextSetup(context).build();

        api.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson("PG-TEST-001", "Software Engineer")))
            .andExpect(status().isCreated());

        api.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson("pg-test-001", "Changed Title")))
            .andExpect(status().isConflict());

        api.perform(get("/employees/pg-test-001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.employee_id").value("PG-TEST-001"))
            .andExpect(jsonPath("$.title").value("Software Engineer"));
    }

    private static String employeeJson(String id, String title) {
        return """
            {
              "employee_id": "%s",
              "first_name": "Test",
              "last_name": "Employee",
              "email": "test@example.com",
              "title": "%s"
            }
            """.formatted(id, title);
    }

    @Test
    void paginationReturnsTheSecondPageAndAnEmptyPageBeyondTheEnd() throws Exception {
        MockMvc api = MockMvcBuilders.webAppContextSetup(context).build();

        api.perform(get("/employees")
                .param("page", "1")
                .param("size", "2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.Employees.length()").value(2))
            .andExpect(jsonPath("$.Employees[0].employee_id").value("E003"))
            .andExpect(jsonPath("$.Employees[1].employee_id").value("E004"));

        api.perform(get("/employees")
                .param("page", "2147483647")
                .param("size", "2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.Employees.length()").value(0));
    }
}