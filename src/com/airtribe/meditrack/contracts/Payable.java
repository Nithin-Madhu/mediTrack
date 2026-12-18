package com.airtribe.meditrack.contracts;

import com.airtribe.meditrack.constants.Constants;

public interface Payable {

    double calculateAmount();

    default double calculateTax() {
        return calculateAmount() * Constants.TAX_RATE;
    }

    default double calculateTotal() {
        return calculateAmount() + calculateTax();
    }
}