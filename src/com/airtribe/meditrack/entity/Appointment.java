package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;
import java.time.LocalDateTime;

public class Appointment extends MedicalEntity implements Cloneable {

    private Doctor doctor;
    private Patient patient;
    private final LocalDateTime dateTime;
    private AppointmentStatus status;

    public Appointment(Doctor doctor, Patient patient, LocalDateTime dateTime) {
        this(IdGenerator.nextId(), doctor, patient, dateTime, AppointmentStatus.PENDING);
    }

    public Appointment(int id, Doctor doctor, Patient patient,
                       LocalDateTime dateTime, AppointmentStatus status) {
        super(id);
        this.doctor = Validator.requireNonNull(doctor, "Doctor");
        this.patient = Validator.requireNonNull(patient, "Patient");
        this.dateTime = Validator.requireNonNull(dateTime, "Date and time");
        this.status = Validator.requireNonNull(status, "Status");
    }

    public Doctor getDoctor() { return doctor; }
    public Patient getPatient() { return patient; }
    public LocalDateTime getDateTime() { return dateTime; }
    public AppointmentStatus getStatus() { return status; }

    public void confirm() {
        if (status != AppointmentStatus.PENDING) {
            throw new InvalidDataException("Only a pending appointment can be confirmed");
        }
        status = AppointmentStatus.CONFIRMED;
    }

    public void cancel() {
        if (status == AppointmentStatus.CANCELLED) {
            throw new InvalidDataException("Appointment is already cancelled");
        }
        status = AppointmentStatus.CANCELLED;
    }

    @Override
    public Appointment clone() {
        try {
            Appointment copy = (Appointment) super.clone();
            copy.doctor = this.doctor.clone();
            copy.patient = this.patient.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Appointment is Cloneable, so this cannot happen", e);
        }
    }

    @Override
    public String getSummary() {
        return "Dr. " + doctor.getName() + " with " + patient.getName()
                + " at " + DateUtil.format(dateTime) + " [" + status + "]";
    }

    public String toCsv() {
        return getId() + "," + doctor.getId() + "," + patient.getId() + ","
                + DateUtil.format(dateTime) + "," + status;
    }
}