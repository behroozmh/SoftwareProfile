package com.org.software.risk;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/risk")
public class RiskController {

    @Autowired
    private RiskService riskService;

    @PostMapping("/create")
    public ResponseEntity<Risk> createRisk(@RequestParam String title,
                                           @RequestParam(required = false) String description,
                                           @RequestParam Double riskScore,
                                           @RequestParam String category,
                                           @RequestParam String status,
                                           @RequestParam(required = false) String softwareCode) {
        Risk risk = riskService.createRisk(title, description, riskScore, category, status, softwareCode);
        return ResponseEntity.ok(risk);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Risk> updateRisk(@PathVariable Long id,
                                           @RequestParam String title,
                                           @RequestParam(required = false) String description,
                                           @RequestParam Double riskScore,
                                           @RequestParam String category,
                                           @RequestParam String status) {
        Risk risk = riskService.updateRisk(id, title, description, riskScore, category, status);
        if (risk == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(risk);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Risk>> getAllRisks() {
        List<Risk> risks = riskService.getAllRisks();
        return ResponseEntity.ok(risks);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Risk>> getRisksByCategory(@PathVariable String category) {
        List<Risk> risks = riskService.getRisksByCategory(category);
        return ResponseEntity.ok(risks);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Risk>> getRisksByStatus(@PathVariable String status) {
        List<Risk> risks = riskService.getRisksByStatus(status);
        return ResponseEntity.ok(risks);
    }

    @GetMapping("/score/{score}")
    public ResponseEntity<List<Risk>> getRisksByScoreGreaterThan(@PathVariable Double score) {
        List<Risk> risks = riskService.getRisksByScoreGreaterThan(score);
        return ResponseEntity.ok(risks);
    }

    @GetMapping("/software/{softwareCode}")
    public ResponseEntity<List<Risk>> getRisksBySoftwareCode(@PathVariable String softwareCode) {
        List<Risk> risks = riskService.getRisksBySoftwareCode(softwareCode);
        return ResponseEntity.ok(risks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Risk> getRiskById(@PathVariable Long id) {
        Risk risk = riskService.getRiskById(id);
        if (risk == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(risk);
    }

    @GetMapping("/title/{title}")
    public ResponseEntity<Risk> getRiskByTitle(@PathVariable String title) {
        Risk risk = riskService.getRiskByTitle(title);
        if (risk == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(risk);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteRisk(@PathVariable Long id) {
        riskService.deleteRisk(id);
        return ResponseEntity.ok().build();
    }
}