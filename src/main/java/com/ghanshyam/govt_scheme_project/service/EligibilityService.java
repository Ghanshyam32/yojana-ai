package com.ghanshyam.govt_scheme_project.service;

import com.ghanshyam.govt_scheme_project.model.MatchResult;
import com.ghanshyam.govt_scheme_project.model.Scheme;
import com.ghanshyam.govt_scheme_project.model.UserProfile;
import com.ghanshyam.govt_scheme_project.repository.SchemeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class EligibilityService {

    private final SchemeRepository schemeRepository;
    private final GeminiMatcherService geminiMatcherService;

    public List<MatchResult> checkEligibility(UserProfile profile) {

        // Step 1: Fetch all active schemes from DB
        List<Scheme> allSchemes = schemeRepository.findByIsActiveTrue();
        log.debug("Loaded {} active schemes from DB", allSchemes.size());

        // Step 2: Optional pre-filter to reduce tokens sent to Gemini
        // Filter by income if maxAnnualIncomeInr is set in DB
        List<Scheme> filtered = preFilter(profile, allSchemes);
        log.debug("After pre-filter: {} schemes passed to Gemini", filtered.size());

        // Step 3: Ask Gemini to match — returns Map<schemeCode, reason>
        Map<String, String> geminiMatches = geminiMatcherService.matchSchemes(profile, filtered);
        log.debug("Gemini returned {} matches", geminiMatches.size());

        // Step 4: Hydrate full scheme details and build response
        Map<String, Scheme> schemeMap = new HashMap<>();
        for (Scheme s : filtered) {
            schemeMap.put(s.getSchemeCode(), s);
        }

        List<MatchResult> results = new ArrayList<>();
        for (Map.Entry<String, String> entry : geminiMatches.entrySet()) {
            Scheme scheme = schemeMap.get(entry.getKey());
            if (scheme != null) {
                results.add(new MatchResult(
                        scheme.getSchemeCode(),
                        scheme.getName(),
                        scheme.getBenefitSummary(),
                        entry.getValue(),       // AI-generated reason
                        scheme.getApplyUrl(),
                        scheme.getCategory(),
                        scheme.getMinistry()
                ));
            }
        }

        return results;
    }

    /**
     * Simple pre-filter to reduce number of schemes sent to Gemini.
     * This is just an optimisation — Gemini does the real matching.
     */
    private List<Scheme> preFilter(UserProfile profile, List<Scheme> schemes) {
        long incomeInr = incomeRangeToMaxInr(profile.getIncomeRange());

        return schemes.stream()
                .filter(s -> {
                    // If scheme has income limit and user is above it, skip
                    if (s.getMaxAnnualIncomeInr() != null && incomeInr > s.getMaxAnnualIncomeInr()) {
                        return false;
                    }
                    return true;
                })
                .limit(10)
                .toList();
    }

    private long incomeRangeToMaxInr(String range) {
        return switch (range) {
            case "BELOW_1L" -> 100000;
            case "1L_TO_3L" -> 300000;
            case "3L_TO_8L" -> 800000;
            case "ABOVE_8L" -> Long.MAX_VALUE;
            default -> Long.MAX_VALUE;
        };
    }
}
