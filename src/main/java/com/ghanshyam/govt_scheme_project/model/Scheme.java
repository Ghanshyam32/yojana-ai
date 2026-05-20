package com.ghanshyam.govt_scheme_project.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Array;

@Entity
@Table(name = "schemes")
@Data
public class Scheme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "scheme_code", unique = true, nullable = false)
    private String schemeCode;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    // This is what we send to Gemini for matching
    @Column(name = "eligibility_text", columnDefinition = "TEXT")
    private String eligibilityText;

    @Column(name = "max_annual_income_inr")
    private Long maxAnnualIncomeInr;

    @Column(name = "benefit_summary")
    private String benefitSummary;

    private String category;

    @Column(name = "apply_url")
    private String applyUrl;

    private String ministry;

    @Column(name = "is_active")
    private Boolean isActive = true;
}