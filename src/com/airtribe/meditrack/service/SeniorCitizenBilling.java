package com.airtribe.meditrack.service;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;

public class SeniorCitizenBilling extends StandardBilling {

    @Override
    public Bill generateBill(Appointment appointment) {
        double subtotal = appointment.getDoctor().calculateAmount();
        boolean senior = appointment.getPatient().getAge() >= Constants.SENIOR_AGE;
        double discount = senior ? subtotal * Constants.SENIOR_DISCOUNT_RATE : 0;
        return buildBill(appointment, discount);
    }
}