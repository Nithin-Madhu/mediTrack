package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Patient extends Person implements Cloneable {

    private List<String> medicalHistory = new ArrayList<>();

    public Patient(String name, int age, String phone) {
        super(name, age, phone);
    }

    public Patient(int id, String name, int age, String phone) {
        super(id, name, age, phone);
    }

    public void addHistory(String entry) {
        medicalHistory.add(Validator.requireNonBlank(entry, "History entry"));
    }

    public List<String> getMedicalHistory() {
        return Collections.unmodifiableList(medicalHistory);
    }

    @Override
    public Patient clone() {
        try {
            Patient copy = (Patient) super.clone();
            copy.medicalHistory = new ArrayList<>(this.medicalHistory);
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Patient is Cloneable, so this cannot happen", e);
        }
    }

    public Patient shallowCopy() {
        try {
            return (Patient) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Patient is Cloneable, so this cannot happen", e);
        }
    }

    @Override
    public String getSummary() {
        return "Patient " + super.getSummary() + ", history " + medicalHistory;
    }
}