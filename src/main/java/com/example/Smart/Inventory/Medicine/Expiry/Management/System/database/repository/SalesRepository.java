package com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.repository;

import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.sales;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface SalesRepository extends JpaRepository<sales, Integer> {

    List<sales> findBySaleDate(LocalDate date);

    List<sales> findBySaleDateBetween(LocalDate startDate, LocalDate endDate);

    List<sales> findByNameContainingIgnoreCase(String name);

    @Query("""
        SELECT COUNT(s) > 0
        FROM sales s JOIN s.medName m
        WHERE m.name = :name AND m.batchNumber = :batchNumber
    """)
    boolean isBatchSold(@Param("name") String name,
                        @Param("batchNumber") int batchNumber);
}