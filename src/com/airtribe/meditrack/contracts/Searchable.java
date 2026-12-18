package com.airtribe.meditrack.contracts;

import com.airtribe.meditrack.util.Validator;
import java.util.ArrayList;
import java.util.List;

public interface Searchable<T> {

    List<T> findAll();

    boolean matches(T item, String keyword);

    default List<T> search(String keyword) {
        String key = Validator.requireNonBlank(keyword, "Search keyword").toLowerCase();
        List<T> results = new ArrayList<>();
        for (T item : findAll()) {
            if (matches(item, key)) {
                results.add(item);
            }
        }
        return results;
    }
}