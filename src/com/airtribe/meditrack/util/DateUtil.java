package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.InvalidDataException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DateUtil {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private DateUtil() { }

    public static String format(LocalDateTime dateTime) {
        return dateTime.format(FORMAT);
    }

    public static LocalDateTime parse(String text) {
        try {
            return LocalDateTime.parse(Validator.requireNonBlank(text, "Date"), FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidDataException("Date must look like 2026-12-31 14:30", e);
        }
    }
}