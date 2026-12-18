package com.airtribe.meditrack.contracts;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;

public interface BillingStrategy {
    Bill generateBill(Appointment appointment);
}