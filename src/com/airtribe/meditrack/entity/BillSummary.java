package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.Validator;
import java.util.List;

public final class BillSummary {

    private final int billId;
    private final String patientName;
    private final String doctorName;
    private final double total;
    private final List<String> lineItems;

    public BillSummary(int billId, String patientName, String doctorName,
                       double total, List<String> lineItems) {
        this.billId = billId;
        this.patientName = Validator.requireNonBlank(patientName, "Patient name");
        this.doctorName = Validator.requireNonBlank(doctorName, "Doctor name");
        this.total = total;
        this.lineItems = List.copyOf(Validator.requireNonNull(lineItems, "Line items"));
    }

    public static BillSummary of(Bill bill, Patient patient, Doctor doctor) {
        List<String> items = List.of(
                "Consultation: " + bill.getSubtotal(),
                "Discount: -" + bill.getDiscount(),
                "Tax: " + bill.getTax());
        return new BillSummary(bill.getId(), patient.getName(), doctor.getName(),
                bill.getTotal(), items);
    }

    public int getBillId() { return billId; }
    public String getPatientName() { return patientName; }
    public String getDoctorName() { return doctorName; }
    public double getTotal() { return total; }
    public List<String> getLineItems() { return lineItems; }
}