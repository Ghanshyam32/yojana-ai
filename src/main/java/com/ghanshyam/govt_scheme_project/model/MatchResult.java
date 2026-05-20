// model/MatchResult.java
package com.ghanshyam.govt_scheme_project.model;

import lombok.Data;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
public class MatchResult {
    private String schemeCode;
    private String name;
    private String benefitSummary;
    private String reason;       // One-line reason from Gemini — why this user qualifies
    private String applyUrl;
    private String category;
    private String ministry;
}