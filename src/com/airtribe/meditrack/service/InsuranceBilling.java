package com.airtribe.meditrack.service;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;

public class InsuranceBilling extends StandardBilling {

    @Override
    public Bill generateBill(Appointment appointment) {
        double subtotal = appointment.getDoctor().calculateAmount();
        return buildBill(appointment, subtotal * Constants.INSURANCE_DISCOUNT_RATE);
    }
}