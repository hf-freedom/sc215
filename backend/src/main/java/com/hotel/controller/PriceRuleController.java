package com.hotel.controller;

import com.hotel.model.PriceRule;
import com.hotel.service.PriceRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/price-rules")
public class PriceRuleController {

    @Autowired
    private PriceRuleService priceRuleService;

    @GetMapping
    public ResponseEntity<PriceRule> getCurrentRule() {
        return ResponseEntity.ok(priceRuleService.getCurrentRule());
    }

    @PutMapping
    public ResponseEntity<PriceRule> updateRule(@RequestBody PriceRule rule) {
        return ResponseEntity.ok(priceRuleService.updateRule(rule));
    }

    @PostMapping("/reset")
    public ResponseEntity<PriceRule> resetToDefault() {
        return ResponseEntity.ok(priceRuleService.resetToDefault());
    }
}
