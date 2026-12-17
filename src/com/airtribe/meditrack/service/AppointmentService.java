package com.airtribe.meditrack.service;

import com.airtribe.meditrack.contracts.BillingStrategy;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillSummary;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.Validator;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AppointmentService {

    private final DataStore<Appointment> store = new DataStore<>();

    public Appointment book(Doctor doctor, Patient patient, LocalDateTime when) {
        Validator.requireNonNull(when, "Date and time");
        if (when.isBefore(LocalDateTime.now())) {
            throw new InvalidDataException("Appointment time must be in the future");
        }
        for (Appointment existing : store) {
            boolean sameSlot = existing.getDoctor().equals(doctor)
                    && existing.getDateTime().equals(when);
            if (sameSlot && existing.getStatus() != AppointmentStatus.CANCELLED) {
                throw new InvalidDataException(
                        "Doctor is already booked at " + DateUtil.format(when));
            }
        }
        Appointment appointment = new Appointment(doctor, patient, when);
        store.add(appointment);
        return appointment;
    }

    public Appointment get(int id) throws AppointmentNotFoundException {
        return store.findById(id).orElseThrow(
                () -> new AppointmentNotFoundException("Appointment not found: " + id));
    }

    public void confirm(int id) throws AppointmentNotFoundException {
        get(id).confirm();
    }

    public void cancel(int id) throws AppointmentNotFoundException {
        get(id).cancel();
    }

    public List<Appointment> listAll() {
        return store.findAll(Comparator.comparing(Appointment::getDateTime));
    }

    public List<Appointment> listForDoctor(int doctorId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : listAll()) {
            if (a.getDoctor().getId() == doctorId) {
                result.add(a);
            }
        }
        return result;
    }

    public List<Appointment> listForPatient(int patientId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : listAll()) {
            if (a.getPatient().getId() == patientId) {
                result.add(a);
            }
        }
        return result;
    }

    public BillSummary bill(int appointmentId, BillingStrategy strategy)
            throws AppointmentNotFoundException {
        Appointment a = get(appointmentId);
        Bill bill = strategy.generateBill(a);
        return BillSummary.of(bill, a.getPatient(), a.getDoctor());
    }
}