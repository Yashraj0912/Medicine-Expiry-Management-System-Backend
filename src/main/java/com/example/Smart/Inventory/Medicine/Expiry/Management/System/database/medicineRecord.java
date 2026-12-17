package com.example.Smart.Inventory.Medicine.Expiry.Management.System.database;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "medicine")
@IdClass(MedicineId.class)
public class medicineRecord {

    @Id
    @Column(name = "name")
    private String name;

    @Id
    @Column(name = "BatchNumber")
    private int batchNumber;

    @Column(name = "quantity")
    private int quantity;

    @Column(name = "expiryDate")
    private LocalDate lc;

    @Column(name = "usable")
    private boolean usable;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(int batchNumber) {
        this.batchNumber = batchNumber;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDate getLc() {
        return lc;
    }

    public void setLc(LocalDate lc) {
        this.lc = lc;
    }

    public boolean isUsable() {
        return usable;
    }

    public void setUsable(boolean usable) {
        this.usable = usable;
    }
}