package com.airtribe.meditrack;

public class Main {

    public static void main(String[] args) {

        System.out.println("Starting mediTrack....");

        com.airtribe.meditrack.entity.Person p =
                new com.airtribe.meditrack.entity.Person("Asha", 30, "9876543210");
        System.out.println(p.describe());

    }
}
