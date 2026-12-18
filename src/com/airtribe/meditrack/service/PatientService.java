package com.airtribe.meditrack.service;

import com.airtribe.meditrack.contracts.Searchable;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PatientService implements Searchable<Patient> {

    private final DataStore<Patient> store = new DataStore<>();

    public Patient add(Patient patient) {
        store.add(patient);
        return patient;
    }

    public Patient getById(int id) {
        return store.findById(id)
                .orElseThrow(() -> new InvalidDataException("Patient not found: " + id));
    }

    public void remove(int id) {
        if (!store.remove(id)) {
            throw new InvalidDataException("Patient not found: " + id);
        }
    }

    public Optional<Patient> searchPatient(int id) {
        return store.findById(id);
    }

    public List<Patient> searchPatient(String name) {
        String key = Validator.requireNonBlank(name, "Name").toLowerCase();
        List<Patient> result = new ArrayList<>();
        for (Patient p : store) {
            if (p.getName().toLowerCase().contains(key)) {
                result.add(p);
            }
        }
        return result;
    }

    public List<Patient> searchPatient(int minAge, int maxAge) {
        if (minAge > maxAge) {
            throw new InvalidDataException("Minimum age cannot exceed maximum age");
        }
        List<Patient> result = new ArrayList<>();
        for (Patient p : store) {
            if (p.getAge() >= minAge && p.getAge() <= maxAge) {
                result.add(p);
            }
        }
        return result;
    }

    @Override
    public List<Patient> findAll() {
        return store.findAll();
    }

    @Override
    public boolean matches(Patient patient, String keyword) {
        return patient.getName().toLowerCase().contains(keyword)
                || patient.getPhone().contains(keyword);
    }

    public void saveToFile(String path) {
        List<String> lines = new ArrayList<>();
        for (Patient p : store) lines.add(p.toCsv());   // use Patient for PatientService
        CSVUtil.write(path, "id,name,age,phone,history", lines);
    }

    public void loadFromFile(String path) {
        for (Patient p : CSVUtil.read(path, Patient::fromCsv)) {   // Patient::fromCsv for PatientService
            store.add(p);
            IdGenerator.advanceTo(p.getId());
        }
    }
}