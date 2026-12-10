package com.example.restservice.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeIdNormalizerTest {

    @ParameterizedTest
    @CsvSource({
        "'e001', 'E001'",
        "'E001', 'E001'",
        "' e001', 'E001'",
        "'e001 ', 'E001'",
        "' e001 ', 'E001'",
        "'emp123', 'EMP123'",
        "'   ', ''",
        "'', ''"
    })
    void testNormalizeEmployeeId(String input, String expected) {

        String result = EmployeeIdNormalizer.normalize(input);

        assertEquals(expected, result);
    }

    @Test
    void testNullEmployeeId() {

        assertNull(EmployeeIdNormalizer.normalize(null));
    }

    @Test
    void testNormalizationIdempotency() {

        String firstResult =
            EmployeeIdNormalizer.normalize(" e001 ");

        String secondResult =
            EmployeeIdNormalizer.normalize(firstResult);

        assertEquals(firstResult, secondResult);
        assertEquals("E001", secondResult);
    }
}