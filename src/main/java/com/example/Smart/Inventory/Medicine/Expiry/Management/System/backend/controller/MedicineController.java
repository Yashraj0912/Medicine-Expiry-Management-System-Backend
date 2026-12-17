package com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.controller;

import com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.service.ExpiryService;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.service.MedicineService;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.service.QuantityService;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.medicineRecord;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/medicines")
@CrossOrigin(origins = "*")
public class MedicineController {

    private final MedicineService medicineService;
    private final QuantityService quantityService;
    private final ExpiryService expiryService;

    public MedicineController(MedicineService medicineService,
                              QuantityService quantityService,
                              ExpiryService expiryService) {
        this.medicineService = medicineService;
        this.quantityService = quantityService;
        this.expiryService = expiryService;
    }

    // POST /api/medicines : add new medicine batch
    @PostMapping
    public ResponseEntity<medicineRecord> addMedicine(@RequestBody medicineRecord medicine) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(medicineService.addMedicineBatch(medicine));
    }

    // GET /api/medicines  or  /api/medicines?name=para
    @GetMapping
    public List<medicineRecord> getMedicines(@RequestParam(required = false) String name) {
        if (name != null && !name.isBlank()) {
            return medicineService.searchMedicine(name);
        }
        return medicineService.getAllMedicines();
    }

    // GET /api/medicines/{name}/{batchNumber} : one batch
    @GetMapping("/{name}/{batchNumber}")
    public medicineRecord getBatch(@PathVariable String name,
                                   @PathVariable int batchNumber) {
        return medicineService.getMedicineBatch(name, batchNumber);
    }

    // PUT /api/medicines/{name}/{batchNumber} : update batch
    @PutMapping("/{name}/{batchNumber}")
    public medicineRecord updateMedicine(@PathVariable String name,
                                         @PathVariable int batchNumber,
                                         @RequestBody medicineRecord medicine) {
        medicine.setName(name);
        medicine.setBatchNumber(batchNumber);
        return medicineService.updateMedicineBatch(medicine);
    }

    // DELETE /api/medicines/{name}/{batchNumber} : remove expired batch only
    @DeleteMapping("/{name}/{batchNumber}")
    public Map<String, String> removeExpiredBatch(@PathVariable String name,
                                                  @PathVariable int batchNumber) {
        medicineService.removeExpiredBatch(name, batchNumber);
        return Map.of("message", "Expired batch removed");
    }

    // GET /api/medicines/low-stock : critical (<20) and warning (20-49)
    @GetMapping("/low-stock")
    public Map<String, Map<String, Integer>> getLowStock() {
        Map<String, Map<String, Integer>> result = new LinkedHashMap<>();
        result.put("critical", quantityService.getCriticalStock());
        result.put("warning", quantityService.getWarningStock());
        return result;
    }

    // GET /api/medicines/expiring : critical (<10 days / expired) and warning (10-19 days)
    @GetMapping("/expiring")
    public Map<String, List<medicineRecord>> getExpiring() {
        Map<String, List<medicineRecord>> result = new LinkedHashMap<>();
        result.put("critical", expiryService.getCriticalExpiry());
        result.put("warning", expiryService.getWarningExpiry());
        return result;
    }
}