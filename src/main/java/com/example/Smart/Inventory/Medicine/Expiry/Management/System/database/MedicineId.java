package com.example.Smart.Inventory.Medicine.Expiry.Management.System.database;

import java.io.Serializable;
import java.util.Objects;

public class MedicineId implements Serializable {

    private String name;
    private int batchNumber;

    public MedicineId() {}

    public MedicineId(String name, int batchNumber) {
        this.name = name;
        this.batchNumber = batchNumber;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof MedicineId)) return false;

        MedicineId that = (MedicineId) obj;

        return batchNumber == that.batchNumber
                && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, batchNumber);
    }
}