package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.InvalidDataException;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.Function;

public final class CSVUtil {

    private CSVUtil() { }

    public static void write(String path, List<String> lines) {
        try {
            Path file = Path.of(path);
            Files.createDirectories(file.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(file)) {
                for (String line : lines) {
                    writer.write(line);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new InvalidDataException("Could not write file: " + path, e);
        }
    }

    public static <T> List<T> read(String path, Function<String[], T> parser) {
        List<T> results = new ArrayList<>();
        Path file = Path.of(path);
        if (!Files.exists(file)) {
            return results;
        }
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            int lineNumber = 0;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (first) { first = false; continue; } // skip header
                if (line.isBlank()) continue;
                try {
                    results.add(parser.apply(line.split(",", -1)));
                } catch (Exception e) {
                    throw new InvalidDataException(
                            "Bad data at " + path + " line " + lineNumber + ": " + line, e);
                }
            }
        } catch (IOException e) {
            throw new InvalidDataException("Could not read file: " + path, e);
        }
        return results;
    }

    public static void write(String path, String header, List<String> lines) {
        List<String> withHeader = new ArrayList<>();
        withHeader.add(header);
        withHeader.addAll(lines);
        write(path, withHeader);
    }
}