package com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.service;

import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.medicineRecord;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.repository.MedicineRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class QuantityService {

    private final MedicineRepository medicineRepository;

    public QuantityService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    // Calculate combined stock for each medicine
    public Map<String, Integer> getTotalStockByMedicine() {

        LocalDate today = LocalDate.now();

        return medicineRepository.findAll()
                .stream()
                .filter(medicine ->
                        medicine.getLc() != null &&
                                !medicine.getLc().isBefore(today))
                .collect(Collectors.groupingBy(
                        medicineRecord::getName,
                        Collectors.summingInt(
                                medicineRecord::getQuantity
                        )
                ));
    }

    // Medicines with critical stock (below 20)
    public Map<String, Integer> getCriticalStock() {

        return getTotalStockByMedicine()
                .entrySet()
                .stream()
                .filter(entry -> entry.getValue() < 20)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue
                ));
    }

    // Medicines with warning stock (20 to 49)
    public Map<String, Integer> getWarningStock() {

        return getTotalStockByMedicine()
                .entrySet()
                .stream()
                .filter(entry ->
                        entry.getValue() >= 20 &&
                                entry.getValue() < 50
                )
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue
                ));
    }

    // Get all stock information
    public Map<String, Integer> getAllStock() {
        return getTotalStockByMedicine();
    }
}