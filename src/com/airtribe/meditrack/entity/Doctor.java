package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.contracts.Payable;
import com.airtribe.meditrack.util.Validator;

public class Doctor extends Person implements Cloneable, Payable {

    private Specialization specialization;
    private double consultationFee;

    public Doctor(String name, int age, String phone,
                  Specialization specialization, double consultationFee) {
        super(name, age, phone);
        this.specialization = Validator.requireNonNull(specialization, "Specialization");
        this.consultationFee = Validator.requirePositive(consultationFee, "Consultation fee");
    }

    public Doctor(int id, String name, int age, String phone,
                  Specialization specialization, double consultationFee) {
        super(id, name, age, phone);
        this.specialization = Validator.requireNonNull(specialization, "Specialization");
        this.consultationFee = Validator.requirePositive(consultationFee, "Consultation fee");
    }

    public Specialization getSpecialization() { return specialization; }
    public double getConsultationFee() { return consultationFee; }

    public void setSpecialization(Specialization specialization) {
        this.specialization = Validator.requireNonNull(specialization, "Specialization");
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = Validator.requirePositive(consultationFee, "Consultation fee");
    }

    @Override
    public String getSummary() {
        return "Dr. " + super.getSummary() + ", " + specialization.getDisplayName()
                + ", fee " + consultationFee;
    }

    @Override
    public Doctor clone() {
        try {
            Doctor clone = (Doctor) super.clone();
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

    @Override
    public double calculateAmount() {
        return consultationFee;
    }

    public String toCsv() {
        return getId() + "," + getName() + "," + getAge() + "," + getPhone() + ","
                + specialization + "," + consultationFee;
    }

    public static Doctor fromCsv(String[] f) {
        return new Doctor(Integer.parseInt(f[0]), f[1], Integer.parseInt(f[2]), f[3],
                Specialization.valueOf(f[4]), Double.parseDouble(f[5]));
    }
}