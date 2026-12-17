package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.MedicalEntity;
import com.airtribe.meditrack.exception.InvalidDataException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DataStore<T extends MedicalEntity> implements Iterable<T> {

    private final Map<Integer, T> items = new LinkedHashMap<>();

    public void add(T item) {
        Validator.requireNonNull(item, "Item");
        if (items.containsKey(item.getId())) {
            throw new InvalidDataException("Duplicate id: " + item.getId());
        }
        items.put(item.getId(), item);
    }

    public Optional<T> findById(int id) {
        return Optional.ofNullable(items.get(id));
    }

    public boolean remove(int id) {
        return items.remove(id) != null;
    }

    public List<T> findAll() {
        return new ArrayList<>(items.values());
    }

    public List<T> findAll(Comparator<? super T> order) {
        List<T> sorted = findAll();
        sorted.sort(order);
        return sorted;
    }

    public int size() {
        return items.size();
    }

    @Override
    public Iterator<T> iterator() {
        return findAll().iterator();
    }
}