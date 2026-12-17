package com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.controller;

import com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.service.SalesService;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.sales;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/sales")
@CrossOrigin(origins = "*")
public class SalesController {

    private final SalesService salesService;

    public SalesController(SalesService salesService) {
        this.salesService = salesService;
    }

    // POST /api/sales : record a sale (stock is reduced automatically)
    @PostMapping
    public ResponseEntity<sales> recordSale(@RequestBody sales sale) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(salesService.recordSale(sale));
    }

    // GET /api/sales
    // optional filters: ?date=2026-12-17 | ?year=2026&month=12 | ?year=2026 | ?customer=ravi
    @GetMapping
    public List<sales> getSales(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) String customer) {

        if (customer != null && !customer.isBlank()) {
            return salesService.searchSalesByCustomer(customer);
        }
        if (date != null) {
            return salesService.getDailySales(date);
        }
        if (year != null && month != null) {
            return salesService.getMonthlySales(year, month);
        }
        if (year != null) {
            return salesService.getYearlySales(year);
        }
        return salesService.getAllSales();
    }
}
