
package com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.repository;

import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.sales;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface SalesRepository extends JpaRepository<sales, Integer> {

    List<sales> findBySaleDate(LocalDate date);

    List<sales> findBySaleDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    List<sales> findByNameContainingIgnoreCase(String name);
}
