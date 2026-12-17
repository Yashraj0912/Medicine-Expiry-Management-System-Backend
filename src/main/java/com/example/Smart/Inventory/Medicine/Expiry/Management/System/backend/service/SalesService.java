package com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.service;

import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.*;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class SalesService {

    private final SalesRepository salesRepository;
    private final MedicineRepository medicineRepository;

    public SalesService(
            SalesRepository salesRepository,
            MedicineRepository medicineRepository) {
        this.salesRepository = salesRepository;
        this.medicineRepository = medicineRepository;
    }

    @Transactional
    public sales recordSale(sales sale) {

        if (sale.getMedName() == null || sale.getMedName().isEmpty()) {
            throw new RuntimeException("No medicines selected");
        }

        for (medicineRecord selectedMedicine : sale.getMedName()) {

            MedicineId id = new MedicineId(
                    selectedMedicine.getName(),
                    selectedMedicine.getBatchNumber()
            );

            medicineRecord medicine = medicineRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Batch not found"));

            if (medicine.getLc() == null ||
                    medicine.getLc().isBefore(LocalDate.now())) {
                throw new RuntimeException("Cannot sell expired medicine");
            }

            if (medicine.getQuantity() <= 0) {
                throw new RuntimeException("Insufficient stock");
            }

            medicine.setQuantity(medicine.getQuantity() - 1);
            medicineRepository.save(medicine);
        }

        sale.setSaleDate(LocalDate.now());

        return salesRepository.save(sale);
    }

    public List<sales> getAllSales() {
        return salesRepository.findAll();
    }

    public List<sales> getDailySales(LocalDate date) {
        return salesRepository.findBySaleDate(date);
    }

    public List<sales> getMonthlySales(int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        return salesRepository.findBySaleDateBetween(startDate, endDate);
    }

    public List<sales> getYearlySales(int year) {
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);

        return salesRepository.findBySaleDateBetween(startDate, endDate);
    }

    public List<sales> searchSalesByCustomer(String name) {
        return salesRepository.findByNameContainingIgnoreCase(name);
    }
}