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

    // RED: expired or expires in less than 10 days (change immediately)
    public List<medicineRecord> getCriticalExpiry() {
        LocalDate limit = LocalDate.now().plusDays(10);
        return medicineRepository.findByLcBefore(limit);
    }

    // YELLOW: expires in 10 to 19 days (warning only)
    public List<medicineRecord> getWarningExpiry() {
        LocalDate today = LocalDate.now();
        return medicineRepository.findByLcBetween(
                today.plusDays(10), today.plusDays(19));
    }
}