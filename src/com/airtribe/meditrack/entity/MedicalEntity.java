package com.airtribe.meditrack.entity;

import java.util.Objects;

public abstract class MedicalEntity {

    private final int id;

    protected MedicalEntity(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public abstract String getSummary();

    public String describe() {
        return "[" + getClass().getSimpleName() + " #" + id + "] " + getSummary();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((MedicalEntity) o).id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}