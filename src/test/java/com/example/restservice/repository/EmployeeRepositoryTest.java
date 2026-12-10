package com.example.restservice.repository;

import com.example.restservice.model.Employee;
import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.IntPredicate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeRepositoryTest {

    private EmployeeRepository repository;

    @BeforeEach
    void setup() {
        repository = new InMemoryEmployeeRepository();
    }

    private int executeConcurrentOperations(
            int threadCount, IntPredicate operation) throws Exception {

        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);

        List<Future<Boolean>> results = new ArrayList<>();

        try (ExecutorService executor =
                Executors.newFixedThreadPool(threadCount)) {

            for (int i = 0; i < threadCount; i++) {

                int index = i;

                results.add(executor.submit(() -> {
                    ready.countDown();

                    if (!start.await(10, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Start timeout");
                    }

                    return operation.test(index);
                }));
            }

            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();

            int successCount = 0;

            for (Future<Boolean> result : results) {
                if (result.get(5, TimeUnit.SECONDS)) {
                    successCount++;
                }
            }

            return successCount;
        }
    }

    @Test
    void testFindAllEmployees() {

        List<Employee> employees = repository.findAll();

        assertEquals(4, employees.size());
    }

    @Test
    void testFindEmployeeById() {

        Employee employee = repository.findById("E001")
                .orElseThrow();

        assertEquals("Yoga", employee.getFirst_name());
        assertEquals("Sri", employee.getLast_name());
    }

    @Test
    void testFindNonExistentEmployee() {

        assertTrue(repository.findById("E999").isEmpty());
    }

    @Test
    void testAddEmployee() {

        Employee employee = new Employee(
            "E005", "David", "Wong",
            "david@example.com", "Developer"
        );

        assertTrue(repository.add(employee));
        assertEquals(5, repository.findAll().size());
        assertTrue(repository.findById("E005").isPresent());
    }

    @Test
    void testDuplicateEmployeeId() {

        Employee employee = new Employee(
            "E001", "David", "Wong",
            "david@example.com", "Developer"
        );

        assertFalse(repository.add(employee));
        assertEquals(4, repository.findAll().size());

        assertEquals("Yoga", repository.findById("E001")
                .orElseThrow().getFirst_name());
    }

    @Test
    void testUpdateEmployee() {

        Employee employee = new Employee(
            "E001", "Yoga", "Sri",
            "yoga@example.com", "Senior Developer"
        );

        var result = repository.update("E001", employee);

        assertTrue(result.isPresent());

        assertEquals("Senior Developer",
            repository.findById("E001")
                .orElseThrow().getTitle());

        assertEquals(4, repository.findAll().size());
    }

    @Test
    void testUpdateNonExistentEmployee() {

        Employee employee = new Employee(
            "E999", "David", "Wong",
            "david@example.com", "Developer"
        );

        assertTrue(repository.update("E999", employee).isEmpty());
        assertEquals(4, repository.findAll().size());
    }

    @Test
    void testDeleteEmployee() {

        assertTrue(repository.deleteById("E001"));
        assertTrue(repository.findById("E001").isEmpty());
        assertEquals(3, repository.findAll().size());
    }

    @Test
    void testDeleteNonExistentEmployee() {

        assertFalse(repository.deleteById("E999"));
        assertEquals(4, repository.findAll().size());
    }

    @Test
    void testEmployeeIdNormalization() {

        assertTrue(repository.findById(" e001 ").isPresent());

        assertEquals("E001", repository.findById("e001")
                .orElseThrow().getEmployee_id());
    }

    @Test
    void testDefensiveCopy() {

        Employee employee = repository.findById("E001")
                .orElseThrow();

        employee.setTitle("CEO");

        Employee original = repository.findById("E001")
                .orElseThrow();

        assertEquals("Software Engineer", original.getTitle());
    }

    @Test
    void testInsertionOrderPreserved() {

        List<String> ids = repository.findAll()
                .stream()
                .map(Employee::getEmployee_id)
                .toList();

        assertEquals(
            List.of("E001", "E002", "E003", "E004"),
            ids
        );
    }

    @Test
    void testConcurrentDuplicateInsertion() throws Exception {

        int successCount = executeConcurrentOperations(10, index -> {

            Employee employee = new Employee(
                "E005", "David", "Wong",
                "david@example.com", "Developer"
            );

            return repository.add(employee);
        });

        assertEquals(1, successCount);
        assertEquals(5, repository.findAll().size());
        assertTrue(repository.findById("E005").isPresent());
    }

    @Test
    void testConcurrentUniqueInsertion() throws Exception {

        int successCount = executeConcurrentOperations(10, index -> {

            Employee employee = new Employee(
                "E" + (100 + index),
                "Employee" + index,
                "Test",
                "employee" + index + "@example.com",
                "Developer"
            );

            return repository.add(employee);
        });

        assertEquals(10, successCount);
        assertEquals(14, repository.findAll().size());

        for (int i = 0; i < 10; i++) {
            assertTrue(repository.findById("E" + (100 + i))
                    .isPresent());
        }
    }

    @Test
    void testConcurrentDeletion() throws Exception {

        int successCount = executeConcurrentOperations(
            10, index -> repository.deleteById("E001")
        );

        assertEquals(1, successCount);
        assertEquals(3, repository.findAll().size());
        assertTrue(repository.findById("E001").isEmpty());
    }

    @Test
    void testUpdateEmployeeIdempotency() {

        Employee employee = new Employee(
            "E001", "Yoga", "Sri",
            "yoga@example.com", "Senior Software Engineer"
        );

        assertTrue(repository.update("E001", employee).isPresent());
        assertTrue(repository.update("E001", employee).isPresent());

        Employee result = repository.findById("E001")
                .orElseThrow();

        assertEquals("Senior Software Engineer", result.getTitle());
        assertEquals(4, repository.findAll().size());
    }    

    @Test
    void testDefensiveCopyAfterInsertion() {

        Employee employee = new Employee(
            "E005", "David", "Wong",
            "david@example.com", "Developer"
        );

        assertTrue(repository.add(employee));

        employee.setFirst_name("Modified");

        Employee storedEmployee = repository.findById("E005")
                .orElseThrow();

        assertEquals("David", storedEmployee.getFirst_name());
    }

    @Test
    void testEmployeeCollectionProtection() {

        List<Employee> employees = repository.findAll();

        assertThrows(
            UnsupportedOperationException.class,
            employees::clear
        );

        assertEquals(4, repository.findAll().size());
    }

    @Test
    void testDeletePreservesOtherEmployees() {

        assertTrue(repository.deleteById("E001"));

        assertTrue(repository.findById("E002").isPresent());
        assertTrue(repository.findById("E003").isPresent());
        assertTrue(repository.findById("E004").isPresent());

        assertEquals(3, repository.findAll().size());
    }
}