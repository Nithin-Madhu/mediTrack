package com.airtribe.meditrack.test;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.contracts.BillingStrategy;
import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.*;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.DateUtil;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testValidatorRejectsBadAge();
        testPersonConstructorChaining();
        testPatientDeepClone();
        testAppointmentDeepCloneCopiesPatientAndDoctor();
        testBillSummaryIsImmutable();
        testDataStoreRejectsDuplicateId();
        testPatientSearchOverloads();
        testBillingStrategiesGiveDifferentTotals();
        testAppointmentNotFoundIsChecked();
        testDoubleBookingRejected();
        testAverageFeeAndAppointmentsPerDoctor();


        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS: " + name);
        } else {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }

    private static void testValidatorRejectsBadAge() {
        try {
            new Patient("Test", 200, "9876543210");
            check("Validator rejects out-of-range age", false);
        } catch (InvalidDataException e) {
            check("Validator rejects out-of-range age", true);
        }
    }

    private static void testPersonConstructorChaining() {
        Patient p = new Patient("Asha", 30, "9876543210");
        check("Constructor chaining assigns an id", p.getId() > 0);
    }

    private static void testPatientDeepClone() {
        Patient original = new Patient("Ravi", 40, "9123456780");
        original.addHistory("Fever");
        Patient deep = original.clone();
        original.addHistory("Cough");
        check("Deep clone does not share history list",
                deep.getMedicalHistory().size() == 1
                        && original.getMedicalHistory().size() == 2);
    }

    private static void testAppointmentDeepCloneCopiesPatientAndDoctor() {
        Doctor d = new Doctor("Meera", 45, "9000000001", Specialization.CARDIOLOGY, 800);
        Patient p = new Patient("Ravi", 40, "9123456780");
        Appointment a = new Appointment(d, p, LocalDateTime.now().plusDays(1));
        Appointment copy = a.clone();
        a.getPatient().addHistory("Fever");
        check("Appointment clone copies its patient, not just the reference",
                copy.getPatient().getMedicalHistory().isEmpty());
    }

    private static void testBillSummaryIsImmutable() {
        Doctor d = new Doctor("Meera", 45, "9000000001", Specialization.CARDIOLOGY, 800);
        Patient p = new Patient("Ravi", 40, "9123456780");
        Bill bill = new Bill(1, 800, 0, 144);
        BillSummary summary = BillSummary.of(bill, p, d);
        boolean threw = false;
        try {
            summary.getLineItems().add("hack");
        } catch (UnsupportedOperationException e) {
            threw = true;
        }
        check("BillSummary line items cannot be modified", threw);
    }

    private static void testDataStoreRejectsDuplicateId() {
        DataStore<Doctor> store = new DataStore<>();
        Doctor d = new Doctor("Meera", 45, "9000000001", Specialization.CARDIOLOGY, 800);
        store.add(d);
        boolean threw = false;
        try {
            store.add(d);
        } catch (InvalidDataException e) {
            threw = true;
        }
        check("DataStore rejects a duplicate id", threw);
    }

    private static void testPatientSearchOverloads() {
        PatientService service = new PatientService();
        Patient senior = service.add(new Patient("Ravi", 65, "9123456780"));
        service.add(new Patient("Asha", 30, "9876543210"));

        boolean byId = service.searchPatient(senior.getId()).isPresent();
        boolean byName = service.searchPatient("rav").size() == 1;
        boolean byAgeRange = service.searchPatient(60, 70).size() == 1;
        check("searchPatient overloads by id, name and age range",
                byId && byName && byAgeRange);
    }

    private static void testBillingStrategiesGiveDifferentTotals() {
        DoctorService doctors = new DoctorService();
        PatientService patients = new PatientService();
        AppointmentService appointments = new AppointmentService();

        Doctor d = doctors.add(new Doctor("Meera", 45, "9000000001", Specialization.CARDIOLOGY, 1000));
        Patient senior = patients.add(new Patient("Ravi", 65, "9123456780"));
        Appointment a = appointments.book(d, senior, LocalDateTime.now().plusDays(1));
        try {
            appointments.confirm(a.getId());
        } catch (AppointmentNotFoundException e) {
            check("Billing strategies give different totals", false);
            return;
        }

        List<BillingStrategy> strategies = List.of(
                new StandardBilling(), new InsuranceBilling(), new SeniorCitizenBilling());
        double standard = strategies.get(0).generateBill(a).getTotal();
        double insurance = strategies.get(1).generateBill(a).getTotal();
        double senior1 = strategies.get(2).generateBill(a).getTotal();
        check("Billing strategies give different totals",
                standard != insurance && standard != senior1);
    }

    private static void testAppointmentNotFoundIsChecked() {
        AppointmentService appointments = new AppointmentService();
        boolean threw = false;
        try {
            appointments.get(99999);
        } catch (AppointmentNotFoundException e) {
            threw = true;
        }
        check("Getting an unknown appointment id throws AppointmentNotFoundException", threw);
    }

    private static void testDoubleBookingRejected() {
        DoctorService doctors = new DoctorService();
        PatientService patients = new PatientService();
        AppointmentService appointments = new AppointmentService();

        Doctor d = doctors.add(new Doctor("Meera", 45, "9000000001", Specialization.CARDIOLOGY, 800));
        Patient p = patients.add(new Patient("Ravi", 40, "9123456780"));
        LocalDateTime when = LocalDateTime.now().plusDays(2);
        appointments.book(d, p, when);

        boolean threw = false;
        try {
            appointments.book(d, p, when);
        } catch (InvalidDataException e) {
            threw = true;
        }
        check("Booking the same doctor at the same time twice is rejected", threw);
    }

    private static void testAverageFeeAndAppointmentsPerDoctor() {
        DoctorService doctors = new DoctorService();
        AppointmentService appointments = new AppointmentService();
        PatientService patients = new PatientService();

        Doctor d1 = doctors.add(new Doctor("Meera", 45, "9000000001", Specialization.CARDIOLOGY, 800));
        Doctor d2 = doctors.add(new Doctor("Arjun", 50, "9000000002", Specialization.ORTHOPEDICS, 1200));
        Patient p = patients.add(new Patient("Ravi", 40, "9123456780"));

        appointments.book(d1, p, LocalDateTime.now().plusDays(1));
        appointments.book(d1, p, LocalDateTime.now().plusDays(2));
        appointments.book(d2, p, LocalDateTime.now().plusDays(3));

        double avg = doctors.averageFee();
        Map<Integer, Long> perDoctor = appointments.appointmentsPerDoctor();

        check("Average fee and appointments-per-doctor computed via streams",
                avg == 1000.0
                        && perDoctor.get(d1.getId()) == 2
                        && perDoctor.get(d2.getId()) == 1);
    }
}