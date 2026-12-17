package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

public class Bill extends MedicalEntity {

    private final int appointmentId;
    private final double subtotal;
    private final double discount;
    private final double tax;

    public Bill(int appointmentId, double subtotal, double discount, double tax) {
        this(IdGenerator.nextId(), appointmentId, subtotal, discount, tax);
    }

    public Bill(int id, int appointmentId, double subtotal, double discount, double tax) {
        super(id);
        this.appointmentId = appointmentId;
        this.subtotal = Validator.requirePositive(subtotal, "Subtotal");
        this.discount = Validator.requireNonNegative(discount, "Discount");
        if (discount > subtotal) {
            throw new InvalidDataException("Discount cannot exceed the subtotal");
        }
        this.tax = Validator.requireNonNegative(tax, "Tax");
    }

    public int getAppointmentId() { return appointmentId; }
    public double getSubtotal() { return subtotal; }
    public double getDiscount() { return discount; }
    public double getTax() { return tax; }

    public double getTotal() {
        return subtotal - discount + tax;
    }

    @Override
    public String getSummary() {
        return "Appointment #" + appointmentId + ", total " + getTotal();
    }
}