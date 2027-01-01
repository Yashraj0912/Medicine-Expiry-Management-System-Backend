package com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.service;

import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.medicineRecord;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.repository.MedicineRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ExpiryService {

    private final MedicineRepository medicineRepository;

    public ExpiryService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    // RED: expired or expires in less than 10 days
    public List<medicineRecord> getCriticalExpiry() {
        return inStock(medicineRepository.findByLcBefore(
                LocalDate.now().plusDays(10)));
    }

    // YELLOW: expires in 10 to 19 days
    public List<medicineRecord> getWarningExpiry() {
        LocalDate today = LocalDate.now();
        return inStock(medicineRepository.findByLcBetween(
                today.plusDays(10), today.plusDays(19)));
    }

    private List<medicineRecord> inStock(List<medicineRecord> batches) {
        return batches.stream().filter(m -> m.getQuantity() > 0).toList();
    }
}