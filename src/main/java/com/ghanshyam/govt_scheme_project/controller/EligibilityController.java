// controller/EligibilityController.java
package com.ghanshyam.govt_scheme_project.controller;

import com.ghanshyam.govt_scheme_project.model.MatchResult;
import com.ghanshyam.govt_scheme_project.model.UserProfile;
import com.ghanshyam.govt_scheme_project.service.EligibilityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")  // Tighten this in production
public class EligibilityController {

    private final EligibilityService eligibilityService;

    @PostMapping("/check-eligibility")
    public ResponseEntity<List<MatchResult>> checkEligibility(
            @Valid @RequestBody UserProfile profile) {

        List<MatchResult> results = eligibilityService.checkEligibility(profile);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }
}