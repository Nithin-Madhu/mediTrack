package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

public class Person extends MedicalEntity {

    private String name;
    private int age;
    private String phone;

    public Person(String name, int age, String phone) {
        this(IdGenerator.nextId(), name, age, phone);
    }

    protected Person(int id, String name, int age, String phone) {
        super(id);
        this.name = Validator.requireNonBlank(name, "Name");
        this.age = Validator.requireValidAge(age);
        this.phone = Validator.requireValidPhone(phone);
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public String getPhone() { return phone; }

    public void setName(String name) {
        this.name = Validator.requireNonBlank(name, "Name");
    }

    public void setAge(int age) {
        this.age = Validator.requireValidAge(age);
    }

    public void setPhone(String phone) {
        this.phone = Validator.requireValidPhone(phone);
    }

    @Override
    public String getSummary() {
        return name + ", age " + age + ", phone " + phone;
    }
}