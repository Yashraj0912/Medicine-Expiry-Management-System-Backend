package com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.repository;

import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.MedicineId;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.medicineRecord;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineRepository
        extends JpaRepository<medicineRecord, MedicineId> {

    List<medicineRecord> findByName(String name);

    List<medicineRecord> findByBatchNumber(int batchNumber);

    Optional<medicineRecord> findByNameAndBatchNumber(String name, int batchNumber);

    List<medicineRecord> findByNameContainingIgnoreCase(String name);

    List<medicineRecord> findByQuantityLessThan(int quantity);

    List<medicineRecord> findByQuantity(int quantity);

    List<medicineRecord> findByLcBetween(LocalDate start, LocalDate end);

    List<medicineRecord> findByLcBefore(LocalDate date);

    List<medicineRecord> findByUsableTrue();

    List<medicineRecord> findByUsableFalse();

    // Get total stock grouped by medicine name, excluding expired batches
    @Query("""
        SELECT m.name, SUM(m.quantity)
        FROM medicineRecord m
        WHERE m.lc >= :today
        GROUP BY m.name
    """)
    List<Object[]> getTotalStockByMedicine(@Param("today") LocalDate today);
}