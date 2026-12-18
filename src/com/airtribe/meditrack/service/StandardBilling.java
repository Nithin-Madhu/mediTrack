package com.airtribe.meditrack.service;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.contracts.BillingStrategy;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.exception.InvalidDataException;

public class StandardBilling implements BillingStrategy {

    @Override
    public Bill generateBill(Appointment appointment) {
        return buildBill(appointment, 0);
    }

    protected Bill buildBill(Appointment appointment, double discount) {
        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new InvalidDataException("Only confirmed appointments can be billed");
        }
        double subtotal = appointment.getDoctor().calculateAmount();
        double tax = (subtotal - discount) * Constants.TAX_RATE;
        return new Bill(appointment.getId(), subtotal, discount, tax);
    }
}