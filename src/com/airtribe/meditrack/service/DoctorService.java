package com.airtribe.meditrack.service;

import com.airtribe.meditrack.contracts.Searchable;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class DoctorService implements Searchable<Doctor> {

    private final DataStore<Doctor> store = new DataStore<>();

    public Doctor add(Doctor doctor) {
        store.add(doctor);
        return doctor;
    }

    public Doctor getById(int id) {
        return store.findById(id)
                .orElseThrow(() -> new InvalidDataException("Doctor not found: " + id));
    }

    public void remove(int id) {
        if (!store.remove(id)) {
            throw new InvalidDataException("Doctor not found: " + id);
        }
    }

    public List<Doctor> findBySpecialization(Specialization specialization) {
        List<Doctor> result = new ArrayList<>();
        for (Doctor d : store) {
            if (d.getSpecialization() == specialization) {
                result.add(d);
            }
        }
        return result;
    }

    @Override
    public List<Doctor> findAll() {
        return store.findAll();
    }

    @Override
    public boolean matches(Doctor doctor, String keyword) {
        return doctor.getName().toLowerCase().contains(keyword)
                || doctor.getSpecialization().getDisplayName().toLowerCase().contains(keyword);
    }

    public void saveToFile(String path) {
        List<String> lines = new ArrayList<>();
        for (Doctor d : store) lines.add(d.toCsv());   // use Patient for PatientService
        CSVUtil.write(path, "id,name,age,phone,specialization,fee", lines);
    }

    public void loadFromFile(String path) {
        for (Doctor d : CSVUtil.read(path, Doctor::fromCsv)) {   // Patient::fromCsv for PatientService
            store.add(d);
            IdGenerator.advanceTo(d.getId());
        }
    }

    public double averageFee() {
        return store.findAll().stream()
                .mapToDouble(Doctor::getConsultationFee)
                .average()
                .orElse(0);
    }

    public List<Doctor> findBySpecializationStream(Specialization specialization) {
        return store.findAll().stream()
                .filter(d -> d.getSpecialization() == specialization)
                .sorted(Comparator.comparing(Doctor::getConsultationFee))
                .collect(Collectors.toList());
    }
}