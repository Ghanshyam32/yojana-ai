package com.ghanshyam.govt_scheme_project.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ghanshyam.govt_scheme_project.model.Scheme;
import com.ghanshyam.govt_scheme_project.model.UserProfile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class GeminiMatcherService {

    private final WebClient geminiWebClient;
    private final ObjectMapper objectMapper;

    @Value("${gemini.api-key}")
    private String apiKey;

    @Value("${gemini.api-url}")
    private String apiUrl;

    /**
     * Takes user profile + list of schemes → returns list of matching scheme codes with reasons.
     * Returns a Map<String, String> where key = scheme_code, value = one-line reason.
     */
    public Map<String, String> matchSchemes(UserProfile profile, List<Scheme> schemes) {

        String prompt = buildPrompt(profile, schemes);

        // Build the Gemini API request body
        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                ),
                "generationConfig", Map.of(
                        "temperature", 0.1,          // Low temperature = more deterministic output
                        "maxOutputTokens", 1024,
                        "thinkingConfig", Map.of(
                                "thinkingBudget", 0
                        )
                )
        );

        try {
            String responseBody = geminiWebClient.post()
                    .uri(apiUrl + "?key=" + apiKey)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block(); // Blocking call — fine for MVP, use reactive for scale

            return parseGeminiResponse(responseBody);

        } catch (Exception e) {
            log.error("Gemini API call failed: {}", e.getMessage());
            return Collections.emptyMap(); // Graceful degradation — return empty, caller handles it
        }
    }

    private String buildPrompt(UserProfile profile, List<Scheme> schemes) {

        // Build a readable user profile summary
        String profileText = String.format("""
                        User Profile:
                        - Annual household income: %s
                        - Occupation: %s
                        - Land ownership: %s
                        - Social category: %s
                        - Primary need right now: %s
                        - Age: %s
                        - State: %s
                        - Gender: %s
                        """,
                incomeLabel(profile.getIncomeRange()),
                occupationLabel(profile.getOccupation()),
                landLabel(profile.getLandOwnership()),
                profile.getCategory(),
                profile.getPrimaryNeed(),
                profile.getAge() != null ? profile.getAge() : "not specified",
                profile.getState() != null ? profile.getState() : "not specified",
                profile.getGender() != null ? profile.getGender() : "not specified"
        );

        // Build scheme list — only scheme_code, name, and eligibility_text
        // We do NOT send the full description to save tokens
        StringBuilder schemeList = new StringBuilder();
        for (Scheme s : schemes) {
            schemeList.append(String.format(
                    "SCHEME_CODE: %s\nNAME: %s\nELIGIBILITY: %s\n\n",
                    s.getSchemeCode(), s.getName(), s.getEligibilityText()
            ));
        }

        return String.format("""
                You are an expert on Indian government welfare schemes.
                
                Given the user profile below, identify which government schemes this person likely qualifies for.
                
                %s
                
                Here are the available schemes with their eligibility criteria:
                
                %s
                
                Instructions:
                1. Analyse each scheme's eligibility criteria against the user profile carefully.
                2. Return ONLY schemes where the user clearly meets or likely meets the eligibility criteria.
                3. Prioritise schemes matching the user's primary need.
                4. Return maximum 6 matching schemes, ranked by relevance.
                5. For each match, write a one-sentence reason (max 15 words) explaining why this user qualifies.
                6. If no schemes match, return an empty matches array.
                
                IMPORTANT: Return ONLY valid JSON. No explanation, no markdown, no code fences. Just raw JSON.
                
                Required JSON format:
                {
                  "matches": [
                    {
                      "scheme_code": "SCHEME_CODE_HERE",
                      "reason": "One sentence reason why this user qualifies"
                    }
                  ]
                }
                """, profileText, schemeList);
    }

    private Map<String, String> parseGeminiResponse(String responseBody) {
        Map<String, String> result = new LinkedHashMap<>();

        try {
            JsonNode root = objectMapper.readTree(responseBody);

            // Navigate Gemini response structure: candidates[0].content.parts[0].text
            String text = root
                    .path("candidates").get(0)
                    .path("content")
                    .path("parts").get(0)
                    .path("text")
                    .asText();

            // Strip markdown code fences if Gemini added them despite instructions
            text = text.replaceAll("```json", "").replaceAll("```", "").trim();

            JsonNode parsed = objectMapper.readTree(text);
            JsonNode matches = parsed.path("matches");

            if (matches.isArray()) {
                for (JsonNode match : matches) {
                    String code = match.path("scheme_code").asText();
                    String reason = match.path("reason").asText();
                    if (!code.isEmpty() && !reason.isEmpty()) {
                        result.put(code, reason);
                    }
                }
            }

        } catch (Exception e) {
            log.error("Failed to parse Gemini response: {}", e.getMessage());
            log.debug("Raw Gemini response: {}", responseBody);
        }

        return result;
    }

    // Helper methods to convert code values to readable labels for the prompt
    private String incomeLabel(String code) {
        return switch (code) {
            case "BELOW_1L" -> "Below Rs 1 lakh per year";
            case "1L_TO_3L" -> "Rs 1 to 3 lakh per year";
            case "3L_TO_8L" -> "Rs 3 to 8 lakh per year";
            case "ABOVE_8L" -> "Above Rs 8 lakh per year";
            default -> code;
        };
    }

    private String occupationLabel(String code) {
        return switch (code) {
            case "FARMER" -> "Farmer or agricultural worker";
            case "STUDENT" -> "Student (full-time)";
            case "UNORGANISED" -> "Unorganised sector worker";
            case "SALARIED" -> "Salaried or self-employed";
            case "UNEMPLOYED" -> "Unemployed or job-seeking";
            default -> code;
        };
    }

    private String landLabel(String code) {
        return switch (code) {
            case "NONE" -> "Landless, renting, or homeless";
            case "SMALL" -> "Owns small plot under 2 hectares";
            case "LARGE" -> "Owns more than 2 hectares";
            default -> code;
        };
    }
}