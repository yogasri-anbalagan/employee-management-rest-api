package com.example.restservice.util;

import java.util.Locale;

public final class EmployeeIdNormalizer {

    private EmployeeIdNormalizer() {
    }

    public static String normalize(String id) {

        if (id == null) {
            return null;
        }

        return id.strip().toUpperCase(Locale.ROOT);
    }
}