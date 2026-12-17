package com.airtribe.meditrack.constants;

public final class Constants {

    public static final double TAX_RATE = 0.18;

    public static final String DATA_DIR = "data";
    public static final String PATIENTS_FILE = DATA_DIR + "/patients.csv";
    public static final String DOCTORS_FILE = DATA_DIR + "/doctors.csv";
    public static final String APPOINTMENTS_FILE = DATA_DIR + "/appointments.csv";

    public static final int MIN_AGE = 0;
    public static final int MAX_AGE = 120;

    public static final int ID_START = 1000;

    public static final double INSURANCE_DISCOUNT_RATE = 0.30;
    public static final double SENIOR_DISCOUNT_RATE = 0.10;
    public static final int SENIOR_AGE = 60;

    private Constants() { }
}