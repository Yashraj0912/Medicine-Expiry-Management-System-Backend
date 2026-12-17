package com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.service;

import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.medicineRecord;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.MedicineId;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.repository.MedicineRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class MedicineService {

    private final MedicineRepository medicineRepository;

    public MedicineService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    // Add a new medicine or batch
    public medicineRecord addMedicineBatch(medicineRecord medicine) {

        MedicineId id = new MedicineId(
                medicine.getName(),
                medicine.getBatchNumber()
        );

        if (medicineRepository.existsById(id)) {
            throw new RuntimeException("Batch already exists");
        }

        if (medicine.getQuantity() < 0) {
            throw new RuntimeException("Invalid quantity");
        }

        if (medicine.getLc() == null ||
                medicine.getLc().isBefore(LocalDate.now())) {
            throw new RuntimeException("Invalid expiry date");
        }

        return medicineRepository.save(medicine);
    }

    // Update existing batch details
    public medicineRecord updateMedicineBatch(medicineRecord medicine) {

        MedicineId id = new MedicineId(
                medicine.getName(),
                medicine.getBatchNumber()
        );

        if (!medicineRepository.existsById(id)) {
            throw new RuntimeException("Medicine batch not found");
        }

        return medicineRepository.save(medicine);
    }

    // Get all medicine batches
    public List<medicineRecord> getAllMedicines() {
        return medicineRepository.findAll();
    }

    // Search medicine by name
    public List<medicineRecord> searchMedicine(String name) {
        return medicineRepository.findByNameContainingIgnoreCase(name);
    }

    // Get particular batch
    public medicineRecord getMedicineBatch(
            String name, int batchNumber) {

        return medicineRepository
                .findByNameAndBatchNumber(name, batchNumber)
                .orElseThrow(() ->
                        new RuntimeException("Batch not found"));
    }

    // Remove an expired batch
    @Transactional
    public void removeExpiredBatch(
            String name, int batchNumber) {

        medicineRecord medicine =
                getMedicineBatch(name, batchNumber);

        if (medicine.getLc() == null ||
                !medicine.getLc().isBefore(LocalDate.now())) {
            throw new RuntimeException("Batch is not expired");
        }

        medicineRepository.delete(medicine);
    }
}