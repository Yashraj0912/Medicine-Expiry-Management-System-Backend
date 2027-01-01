package com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.service;

import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.MedicineId;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.medicineRecord;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.repository.MedicineRepository;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.repository.SalesRepository;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.sales;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class SalesService {

    private final SalesRepository salesRepository;
    private final MedicineRepository medicineRepository;

    public SalesService(SalesRepository salesRepository,
                        MedicineRepository medicineRepository) {
        this.salesRepository = salesRepository;
        this.medicineRepository = medicineRepository;
    }

    @Transactional
    public sales recordSale(sales sale) {

        if (sale.getMedName() == null || sale.getMedName().isEmpty()) {
            throw new RuntimeException("No medicines selected");
        }

        // The request holds only name + batchNumber, so collect the real rows
        List<medicineRecord> sold = new ArrayList<>();

        for (medicineRecord selected : sale.getMedName()) {

            MedicineId id = new MedicineId(
                    selected.getName(), selected.getBatchNumber());

            medicineRecord medicine = medicineRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Batch not found"));

            if (medicine.getLc() == null
                    || medicine.getLc().isBefore(LocalDate.now())) {
                throw new RuntimeException("Cannot sell expired medicine");
            }

            if (medicine.getQuantity() <= 0) {
                throw new RuntimeException("Insufficient stock");
            }

            medicine.setQuantity(medicine.getQuantity() - 1);
            sold.add(medicine);
        }

        sale.setId(0); // a client-sent id must not overwrite an old sale
        sale.setMedName(sold);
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
        LocalDate start = LocalDate.of(year, month, 1);
        return salesRepository.findBySaleDateBetween(
                start, start.withDayOfMonth(start.lengthOfMonth()));
    }

    public List<sales> getYearlySales(int year) {
        return salesRepository.findBySaleDateBetween(
                LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
    }

    public List<sales> searchSalesByCustomer(String name) {
        return salesRepository.findByNameContainingIgnoreCase(name);
    }
}