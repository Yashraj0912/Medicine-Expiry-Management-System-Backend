package com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.service;

import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.MedicineId;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.medicineRecord;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.repository.MedicineRepository;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.repository.SalesRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class MedicineService {

    private final MedicineRepository medicineRepository;
    private final SalesRepository salesRepository;

    public MedicineService(MedicineRepository medicineRepository,
                           SalesRepository salesRepository) {
        this.medicineRepository = medicineRepository;
        this.salesRepository = salesRepository;
    }

    public medicineRecord addMedicineBatch(medicineRecord medicine) {

        if (medicine.getName() == null || medicine.getName().isBlank()) {
            throw new RuntimeException("Medicine name is required");
        }

        MedicineId id = new MedicineId(
                medicine.getName(), medicine.getBatchNumber());

        if (medicineRepository.existsById(id)) {
            throw new RuntimeException("Batch already exists");
        }

        if (medicine.getQuantity() < 0) {
            throw new RuntimeException("Invalid quantity");
        }

        if (medicine.getLc() == null
                || medicine.getLc().isBefore(LocalDate.now())) {
            throw new RuntimeException("Invalid expiry date");
        }

        return medicineRepository.save(medicine);
    }

    public medicineRecord updateMedicineBatch(medicineRecord medicine) {

        MedicineId id = new MedicineId(
                medicine.getName(), medicine.getBatchNumber());

        if (!medicineRepository.existsById(id)) {
            throw new RuntimeException("Medicine batch not found");
        }

        if (medicine.getQuantity() < 0) {
            throw new RuntimeException("Invalid quantity");
        }

        if (medicine.getLc() == null) {
            throw new RuntimeException("Expiry date (lc) is required");
        }

        return medicineRepository.save(medicine);
    }

    public List<medicineRecord> getAllMedicines() {
        return medicineRepository.findAll();
    }

    public List<medicineRecord> searchMedicine(String name) {
        return medicineRepository.findByNameContainingIgnoreCase(name);
    }

    public medicineRecord getMedicineBatch(String name, int batchNumber) {
        return medicineRepository
                .findByNameAndBatchNumber(name, batchNumber)
                .orElseThrow(() -> new RuntimeException("Batch not found"));
    }

    @Transactional
    public void removeExpiredBatch(String name, int batchNumber) {

        medicineRecord medicine = getMedicineBatch(name, batchNumber);

        if (medicine.getLc() == null
                || !medicine.getLc().isBefore(LocalDate.now())) {
            throw new RuntimeException("Batch is not expired");
        }

        if (salesRepository.isBatchSold(name, batchNumber)) {
            medicine.setQuantity(0); // keep the row for sales history
        } else {
            medicineRepository.delete(medicine);
        }
    }
}