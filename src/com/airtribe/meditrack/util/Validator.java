package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;

public final class Validator {

    private Validator() { }

    public static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidDataException(field + " must not be empty");
        }
        if (value.contains(",")) {
            throw new InvalidDataException(field + " must not contain commas");
        }
        return value.trim();
    }

    public static int requireValidAge(int age) {
        if (age < Constants.MIN_AGE || age > Constants.MAX_AGE) {
            throw new InvalidDataException("Age must be between "
                    + Constants.MIN_AGE + " and " + Constants.MAX_AGE);
        }
        return age;
    }

    public static double requirePositive(double value, String field) {
        if (value <= 0) {
            throw new InvalidDataException(field + " must be greater than zero");
        }
        return value;
    }

    public static String requireValidPhone(String phone) {
        if (phone == null || !phone.matches("\\d{10}")) {
            throw new InvalidDataException("Phone must be exactly 10 digits");
        }
        return phone;
    }

    public static <T> T requireNonNull(T value, String field) {
        if (value == null) {
            throw new InvalidDataException(field + " must not be null");
        }
        return value;
    }

    public static double requireNonNegative(double value, String field) {
        if (value < 0) {
            throw new InvalidDataException(field + " must not be negative");
        }
        return value;
    }
}