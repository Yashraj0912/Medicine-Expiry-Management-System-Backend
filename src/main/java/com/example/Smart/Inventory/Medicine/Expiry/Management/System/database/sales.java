package com.example.Smart.Inventory.Medicine.Expiry.Management.System.database;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "salesRecord")
public class sales {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;

    @Column(name = "customerName")
    private String name;

    @ManyToMany
    @JoinTable(
            name = "sales_medicines",
            joinColumns = @JoinColumn(name = "sale_id"),
            inverseJoinColumns = {
                    @JoinColumn(name = "medicine_name", referencedColumnName = "name"),
                    @JoinColumn(name = "batch_number", referencedColumnName = "BatchNumber")
            }
    )
    private List<medicineRecord> medName = new ArrayList<>();

    private LocalDate saleDate;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<medicineRecord> getMedName() {
        return medName;
    }

    public void setMedName(List<medicineRecord> medName) {
        this.medName = medName;
    }

    public LocalDate getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(LocalDate saleDate) {
        this.saleDate = saleDate;
    }
}