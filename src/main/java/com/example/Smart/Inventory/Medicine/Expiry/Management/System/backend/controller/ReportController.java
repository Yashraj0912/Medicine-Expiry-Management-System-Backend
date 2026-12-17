package com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.controller;

import com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.service.SalesService;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.sales;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    private final SalesService salesService;

    public ReportController(SalesService salesService) {
        this.salesService = salesService;
    }

    // GET /api/reports/daily-sales  (optional ?date=2026-12-17, default today)
    @GetMapping("/daily-sales")
    public Map<String, Object> dailySales(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate day = (date != null) ? date : LocalDate.now();
        return build("date", day.toString(), salesService.getDailySales(day));
    }

    // GET /api/reports/monthly-sales?year=2026&month=12
    @GetMapping("/monthly-sales")
    public Map<String, Object> monthlySales(@RequestParam int year, @RequestParam int month) {
        return build("period", year + "-" + String.format("%02d", month),
                salesService.getMonthlySales(year, month));
    }

    // GET /api/reports/yearly-sales?year=2026
    @GetMapping("/yearly-sales")
    public Map<String, Object> yearlySales(@RequestParam int year) {
        return build("period", String.valueOf(year), salesService.getYearlySales(year));
    }

    private Map<String, Object> build(String key, String value, List<sales> list) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put(key, value);
        result.put("totalSales", list.size());
        result.put("sales", list);
        return result;
    }
}