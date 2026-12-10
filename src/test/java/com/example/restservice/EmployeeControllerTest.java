package com.example.restservice;

import com.example.restservice.controller.EmployeeController;
import com.example.restservice.service.EmployeeService;
import com.example.restservice.mapper.EmployeeMapper;
import com.example.restservice.repository.InMemoryEmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class EmployeeControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {

        InMemoryEmployeeRepository repository =
            new InMemoryEmployeeRepository();

        EmployeeMapper mapper = new EmployeeMapper();

        EmployeeService service =
            new EmployeeService(repository, mapper);

        EmployeeController controller =
            new EmployeeController(service);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    @Test
    void testGetAllEmployees() throws Exception {

        mockMvc.perform(get("/employees"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.Employees.length()").value(4))
            .andExpect(jsonPath("$.Employees[0].employee_id").value("E001"));
    }

    @Test
    void testAddEmployee() throws Exception {

        // Arrange
        String employeeJson = """
            {
                "employee_id": "E005",
                "first_name": "David",
                "last_name": "Wong",
                "email": "david@example.com",
                "title": "Software Architect"
            }
            """;

        // Act and Assert
        mockMvc.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.employee_id").value("E005"))
            .andExpect(jsonPath("$.first_name").value("David"))
            .andExpect(jsonPath("$.last_name").value("Wong"))
            .andExpect(jsonPath("$.email").value("david@example.com"))
            .andExpect(jsonPath("$.title").value("Software Architect"));
    }

    @Test
    void testGetEmployeesAfterAddingEmployee() throws Exception {

        // Arrange
        String employeeJson = """
            {
                "employee_id": "E005",
                "first_name": "David",
                "last_name": "Wong",
                "email": "david@example.com",
                "title": "Software Architect"
            }
            """;

        // Act - Add employee
        mockMvc.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson))
            .andExpect(status().isCreated());

        // Assert - Retrieve updated employee list
        mockMvc.perform(get("/employees"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.Employees.length()").value(5))
            .andExpect(jsonPath("$.Employees[4].employee_id").value("E005"))
            .andExpect(jsonPath("$.Employees[4].first_name").value("David"))
            .andExpect(jsonPath("$.Employees[4].last_name").value("Wong"));
    }

    @Test
    void testInvalidJsonRequest() throws Exception {

        // Arrange - Malformed JSON
        String invalidJson = """
            {
                "employee_id": "E005",
                "first_name": "David",
            """;

        // Act and Assert
        mockMvc.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
            .andExpect(status().isBadRequest());

        // Verify employee list remains unchanged
        mockMvc.perform(get("/employees"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.Employees.length()").value(4));
    }

    @Test
    void testGetEmployeeByIdFound() throws Exception {

        mockMvc.perform(get("/employees/E001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.employee_id").value("E001"))
            .andExpect(jsonPath("$.first_name").value("Yoga"))
            .andExpect(jsonPath("$.last_name").value("Sri"));
    }

    @Test
    void testGetEmployeeByIdNotFound() throws Exception {

        mockMvc.perform(get("/employees/E999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateEmployeeSuccessfully() throws Exception {

        String employeeJson = """
            {
                "employee_id": "E001",
                "first_name": "Yoga",
                "last_name": "Sri",
                "email": "yoga@example.com",
                "title": "Senior Software Engineer"
            }
            """;

        mockMvc.perform(put("/employees/E001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.employee_id").value("E001"))
            .andExpect(jsonPath("$.title")
                .value("Senior Software Engineer"));

        mockMvc.perform(get("/employees/E001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title")
                .value("Senior Software Engineer"));
    }

    @Test
    void testUpdateEmployeeNotFound() throws Exception {

        String employeeJson = """
            {
                "employee_id": "E999",
                "first_name": "David",
                "last_name": "Wong",
                "email": "david@example.com",
                "title": "Developer"
            }
            """;

        mockMvc.perform(put("/employees/E999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson))
            .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateEmployeeIdMismatch() throws Exception {

        String employeeJson = """
            {
                "employee_id": "E002",
                "first_name": "Yoga",
                "last_name": "Sri",
                "email": "yoga@example.com",
                "title": "Developer"
            }
            """;

        mockMvc.perform(put("/employees/E001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdateEmployeeWithEmptyName() throws Exception {

        String employeeJson = """
            {
                "employee_id": "E001",
                "first_name": "",
                "last_name": "Sri",
                "email": "yoga@example.com",
                "title": "Developer"
            }
            """;

        mockMvc.perform(put("/employees/E001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testDeleteEmployeeSuccessfully() throws Exception {

        mockMvc.perform(delete("/employees/E001"))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));

        mockMvc.perform(get("/employees/E001"))
            .andExpect(status().isNotFound());

        mockMvc.perform(get("/employees"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.Employees.length()").value(3));
    }

    @Test
    void testDeleteEmployeeNotFound() throws Exception {

        mockMvc.perform(delete("/employees/E999"))
            .andExpect(status().isNotFound());

        mockMvc.perform(get("/employees"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.Employees.length()").value(4));
    }

    @Test
    void testDeleteEmployeeIdempotency() throws Exception {

        // First deletion
        mockMvc.perform(delete("/employees/E001"))
            .andExpect(status().isNoContent());

        // Second deletion
        mockMvc.perform(delete("/employees/E001"))
            .andExpect(status().isNotFound());

        // Verify final state
        mockMvc.perform(get("/employees"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.Employees.length()").value(3));

        mockMvc.perform(get("/employees/E001"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testDuplicateEmployeeReturnsConflict() throws Exception {

        String employeeJson = """
            {
                "employee_id": "E001",
                "first_name": "David",
                "last_name": "Wong",
                "email": "david@example.com",
                "title": "Developer"
            }
            """;

        mockMvc.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson))
            .andExpect(status().isConflict());

        mockMvc.perform(get("/employees"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.Employees.length()").value(4));
    }

    @Test
    void testMissingEmployeeId() throws Exception {

        String employeeJson = """
            {
                "first_name": "David",
                "last_name": "Wong",
                "email": "david@example.com",
                "title": "Developer"
            }
            """;

        mockMvc.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testBlankEmployeeId() throws Exception {

        String employeeJson = """
            {
                "employee_id": "   ",
                "first_name": "David",
                "last_name": "Wong",
                "email": "david@example.com",
                "title": "Developer"
            }
            """;

        mockMvc.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateEmployeeWithMissingFields() throws Exception {

        String employeeJson = """
            {
                "employee_id": "E005"
            }
            """;

        mockMvc.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson))
            .andExpect(status().isBadRequest());

        mockMvc.perform(get("/employees"))
            .andExpect(jsonPath("$.Employees.length()").value(4));
    }

    @Test
    void testCreateEmployeeWithBlankName() throws Exception {

        String employeeJson = """
            {
                "employee_id": "E005",
                "first_name": "   ",
                "last_name": "Wong",
                "email": "david@example.com",
                "title": "Developer"
            }
            """;

        mockMvc.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testGetEmployeeWithLowercaseId() throws Exception {

        mockMvc.perform(get("/employees/e001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.employee_id").value("E001"))
            .andExpect(jsonPath("$.first_name").value("Yoga"));
    }

    @Test
    void testDuplicateEmployeeWithSpaces() throws Exception {

        String employeeJson = """
            {
                "employee_id": " e001 ",
                "first_name": "David",
                "last_name": "Wong",
                "email": "david@example.com",
                "title": "Developer"
            }
            """;

        mockMvc.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson))
            .andExpect(status().isConflict());

        mockMvc.perform(get("/employees"))
            .andExpect(jsonPath("$.Employees.length()").value(4));
    }

    @Test
    void testCreateEmployeeWithNormalizedId() throws Exception {

        String employeeJson = """
            {
                "employee_id": " e005 ",
                "first_name": "David",
                "last_name": "Wong",
                "email": "david@example.com",
                "title": "Developer"
            }
            """;

        mockMvc.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.employee_id").value("E005"));

        mockMvc.perform(get("/employees/E005"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.employee_id").value("E005"));
    }

    @Test
    void testInvalidUpdatePreservesOriginalData() throws Exception {

        String employeeJson = """
            {
                "employee_id": "E001",
                "first_name": "",
                "last_name": "Wong",
                "email": "modified@example.com",
                "title": "CEO"
            }
            """;

        mockMvc.perform(put("/employees/E001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson))
            .andExpect(status().isBadRequest());

        mockMvc.perform(get("/employees/E001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.first_name").value("Yoga"))
            .andExpect(jsonPath("$.last_name").value("Sri"))
            .andExpect(jsonPath("$.email").value("yoga@example.com"))
            .andExpect(jsonPath("$.title").value("Software Engineer"));
    }
}