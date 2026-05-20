package com.ghanshyam.govt_scheme_project.model;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserProfile {

    // Annual household income in INR
    // Values: BELOW_1L, 1L_TO_3L, 3L_TO_8L, ABOVE_8L
    @NotNull
    private String incomeRange;

    // Values: FARMER, STUDENT, UNORGANISED, SALARIED, UNEMPLOYED
    @NotNull
    private String occupation;

    // Values: NONE, SMALL (under 2 hectares), LARGE
    @NotNull
    private String landOwnership;

    // Values: GEN, OBC, SC, ST
    @NotNull
    private String category;

    // Values: HOUSING, HEALTH, EDUCATION, INCOME, SKILL
    @NotNull
    private String primaryNeed;

    // Optional fields for better matching
    private Integer age;
    private String state;   // e.g. "UP", "MH", "DL"
    private String gender;  // MALE, FEMALE, OTHER
}