package com.airtribe.meditrack;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.contracts.BillingStrategy;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.DoctorService;
import com.airtribe.meditrack.service.InsuranceBilling;
import com.airtribe.meditrack.service.PatientService;
import com.airtribe.meditrack.service.SeniorCitizenBilling;
import com.airtribe.meditrack.service.StandardBilling;
import com.airtribe.meditrack.util.ConsoleHelper;
import com.airtribe.meditrack.util.DateUtil;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final DoctorService doctorService = new DoctorService();
    private static final PatientService patientService = new PatientService();
    private static final AppointmentService appointmentService = new AppointmentService();
    private static ConsoleHelper console;

    private static final String DOCTORS_FILE = Constants.DOCTORS_FILE;
    private static final String PATIENTS_FILE = Constants.PATIENTS_FILE;
    private static final String APPOINTMENTS_FILE = Constants.APPOINTMENTS_FILE;


    public static void main(String[] args) {
        System.out.println("Starting MediTrack....");
        console = new ConsoleHelper(new Scanner(System.in));
        if (List.of(args).contains("--loadData")) {
            loadData();
        }

        boolean running = true;
        while (running) {
            printMenu();
            int choice = console.readInt("Choose an option: ");
            try {
                switch (choice) {
                    case 1 -> addDoctor();
                    case 2 -> addPatient();
                    case 3 -> bookAppointment();
                    case 4 -> manageAppointment();
                    case 5 -> generateBill();
                    case 6 -> searchDoctors();
                    case 7 -> searchPatients();
                    case 8 -> listAppointments();
                    case 9 -> showAnalytics();
                    case 0 -> { saveData(); running = false; }
                    default -> System.out.println("Unknown option.");
                }
            } catch (InvalidDataException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (AppointmentNotFoundException e) {
                System.out.println("Not found: " + e.getMessage());
            }
        }
        System.out.println("Goodbye.");
    }

    private static void printMenu() {
        System.out.println("""

                === MediTrack ===
                1. Add doctor
                2. Add patient
                3. Book appointment
                4. Confirm / cancel appointment
                5. Generate bill
                6. Search doctors
                7. Search patients
                8. List all appointments
                9. Analytics
                0. Exit""");
    }

    private static void addDoctor() {
        String name = console.readLine("Name: ");
        int age = console.readInt("Age: ");
        String phone = console.readLine("Phone: ");
        System.out.println("Specializations: " + List.of(Specialization.values()));
        Specialization spec = Specialization.valueOf(
                console.readLine("Specialization: ").trim().toUpperCase());
        double fee = console.readDouble("Consultation fee: ");
        Doctor d = doctorService.add(new Doctor(name, age, phone, spec, fee));
        System.out.println("Added: " + d.describe());
    }

    private static void addPatient() {
        String name = console.readLine("Name: ");
        int age = console.readInt("Age: ");
        String phone = console.readLine("Phone: ");
        Patient p = patientService.add(new Patient(name, age, phone));
        System.out.println("Added: " + p.describe());
    }

    private static void bookAppointment() {
        int doctorId = console.readInt("Doctor id: ");
        int patientId = console.readInt("Patient id: ");
        LocalDateTime when = DateUtil.parse(
                console.readLine("Date and time (yyyy-MM-dd HH:mm): "));
        Doctor d = doctorService.getById(doctorId);
        Patient p = patientService.getById(patientId);
        var appointment = appointmentService.book(d, p, when);
        System.out.println("Booked (id " + appointment.getId() + "): " + appointment.describe());
    }

    private static void manageAppointment() throws AppointmentNotFoundException {
        int id = console.readInt("Appointment id: ");
        String action = console.readLine("Confirm or cancel (c/x): ");
        if (action.equalsIgnoreCase("c")) {
            appointmentService.confirm(id);
            System.out.println("Confirmed.");
        } else if (action.equalsIgnoreCase("x")) {
            appointmentService.cancel(id);
            System.out.println("Cancelled.");
        } else {
            System.out.println("Unknown action.");
        }
    }

    private static void generateBill() throws AppointmentNotFoundException {
        int id = console.readInt("Appointment id: ");
        System.out.println("1. Standard  2. Insurance  3. Senior citizen");
        int kind = console.readInt("Billing type: ");
        BillingStrategy strategy = switch (kind) {
            case 2 -> new InsuranceBilling();
            case 3 -> new SeniorCitizenBilling();
            default -> new StandardBilling();
        };
        var summary = appointmentService.bill(id, strategy);
        System.out.println("Bill #" + summary.getBillId() + " for " + summary.getPatientName());
        summary.getLineItems().forEach(System.out::println);
        System.out.println("Total: " + summary.getTotal());
    }

    private static void searchDoctors() {
        String keyword = console.readLine("Search doctors by name or specialization: ");
        for (Doctor d : doctorService.search(keyword)) {
            System.out.println(d.describe());
        }
    }

    private static void searchPatients() {
        String keyword = console.readLine("Search patients by name: ");
        for (Patient p : patientService.searchPatient(keyword)) {
            System.out.println(p.describe());
        }
    }

    private static void listAppointments() {
        for (var a : appointmentService.listAll()) {
            String marker = a.getStatus() == AppointmentStatus.CANCELLED ? "(cancelled) " : "";
            System.out.println(marker + a.describe());
        }
    }

    private static void loadData() {
        doctorService.loadFromFile(DOCTORS_FILE);
        patientService.loadFromFile(PATIENTS_FILE);
        appointmentService.loadFromFile(APPOINTMENTS_FILE, doctorService, patientService);
        System.out.println("Data loaded.");
    }

    private static void saveData() {
        doctorService.saveToFile(DOCTORS_FILE);
        patientService.saveToFile(PATIENTS_FILE);
        appointmentService.saveToFile(APPOINTMENTS_FILE);
        System.out.println("Data saved.");
    }

    private static void showAnalytics() {
        System.out.printf("Average consultation fee: %.2f%n", doctorService.averageFee());
        System.out.println("Appointments per doctor:");
        appointmentService.appointmentsPerDoctor().forEach((doctorId, count) -> {
            String name;
            try {
                name = doctorService.getById(doctorId).getName();
            } catch (InvalidDataException e) {
                name = "Unknown";
            }
            System.out.println("  " + name + " (#" + doctorId + "): " + count);
        });
    }
}