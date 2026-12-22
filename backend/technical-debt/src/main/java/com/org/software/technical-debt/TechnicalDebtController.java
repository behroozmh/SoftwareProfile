package com.org.software.technicaldebt;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/technical-debt")
public class TechnicalDebtController {

    @Autowired
    private TechnicalDebtService technicalDebtService;

    @PostMapping("/create")
    public ResponseEntity<TechnicalDebt> createTechnicalDebt(@RequestParam String title,
                                                           @RequestParam(required = false) String description,
                                                           @RequestParam String debtType,
                                                           @RequestParam String severity,
                                                           @RequestParam(required = false) Double estimatedEffort,
                                                           @RequestParam Double technicalScore,
                                                           @RequestParam String status,
                                                           @RequestParam(required = false) String softwareCode) {
        TechnicalDebt debt = technicalDebtService.createTechnicalDebt(title, description, debtType, severity, estimatedEffort, technicalScore, status, softwareCode);
        return ResponseEntity.ok(debt);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<TechnicalDebt> updateTechnicalDebt(@PathVariable Long id,
                                                           @RequestParam String title,
                                                           @RequestParam(required = false) String description,
                                                           @RequestParam String debtType,
                                                           @RequestParam String severity,
                                                           @RequestParam(required = false) Double estimatedEffort,
                                                           @RequestParam Double technicalScore,
                                                           @RequestParam String status) {
        TechnicalDebt debt = technicalDebtService.updateTechnicalDebt(id, title, description, debtType, severity, estimatedEffort, technicalScore, status);
        if (debt == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(debt);
    }

    @GetMapping("/all")
    public ResponseEntity<List<TechnicalDebt>> getAllTechnicalDebt() {
        List<TechnicalDebt> debts = technicalDebtService.getAllTechnicalDebt();
        return ResponseEntity.ok(debts);
    }

    @GetMapping("/type/{debtType}")
    public ResponseEntity<List<TechnicalDebt>> getTechnicalDebtByType(@PathVariable String debtType) {
        List<TechnicalDebt> debts = technicalDebtService.getTechnicalDebtByType(debtType);
        return ResponseEntity.ok(debts);
    }

    @GetMapping("/severity/{severity}")
    public ResponseEntity<List<TechnicalDebt>> getTechnicalDebtBySeverity(@PathVariable String severity) {
        List<TechnicalDebt> debts = technicalDebtService.getTechnicalDebtBySeverity(severity);
        return ResponseEntity.ok(debts);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<TechnicalDebt>> getTechnicalDebtByStatus(@PathVariable String status) {
        List<TechnicalDebt> debts = technicalDebtService.getTechnicalDebtByStatus(status);
        return ResponseEntity.ok(debts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TechnicalDebt> getTechnicalDebtById(@PathVariable Long id) {
        TechnicalDebt debt = technicalDebtService.getTechnicalDebtById(id);
        if (debt == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(debt);
    }

    @GetMapping("/title/{title}")
    public ResponseEntity<TechnicalDebt> getTechnicalDebtByTitle(@PathVariable String title) {
        TechnicalDebt debt = technicalDebtService.getTechnicalDebtByTitle(title);
        if (debt == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(debt);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteTechnicalDebt(@PathVariable Long id) {
        technicalDebtService.deleteTechnicalDebt(id);
        return ResponseEntity.ok().build();
    }
}