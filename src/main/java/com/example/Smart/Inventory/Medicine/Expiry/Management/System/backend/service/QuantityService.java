package com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.service;

import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.medicineRecord;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.repository.MedicineRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class QuantityService {

    private final MedicineRepository medicineRepository;

    public QuantityService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    // Expired batches count as 0, so a fully expired medicine still shows up
    public Map<String, Integer> getTotalStockByMedicine() {
        LocalDate today = LocalDate.now();
        return medicineRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        medicineRecord::getName,
                        Collectors.summingInt(m ->
                                m.getLc() != null && !m.getLc().isBefore(today)
                                        ? m.getQuantity() : 0)));
    }

    public Map<String, Integer> getCriticalStock() {
        return stockBetween(0, 20);
    }

    public Map<String, Integer> getWarningStock() {
        return stockBetween(20, 50);
    }

    public Map<String, Integer> getAllStock() {
        return getTotalStockByMedicine();
    }

    private Map<String, Integer> stockBetween(int min, int max) {
        return getTotalStockByMedicine().entrySet().stream()
                .filter(e -> e.getValue() >= min && e.getValue() < max)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}