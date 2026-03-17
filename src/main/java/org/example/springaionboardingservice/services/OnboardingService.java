package org.example.springaionboardingservice.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.example.springaionboardingservice.dto.OnboardingDocumentResponse;
import org.example.springaionboardingservice.entity.ClientProfile;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class OnboardingService {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    private static final String ONBOARDING_TEMPLATE = """
            You are a professional banking onboarding assistant.
            Analyze the following client profile and generate an onboarding document.
            
            Client Profile:
            - Client Name : {client_name}
            - Industry    : {industry}
            - Services    : {services}
            - Region      : {region}
            - Tier        : {tier}
            
            STRICT INSTRUCTIONS:
            - Return ONLY valid JSON. No explanation, no markdown, no extra text.
            - Do NOT wrap in ```json blocks.
            - Follow this EXACT schema:
            
            {
              "summary": "2-3 sentence professional onboarding summary",
              "next_steps": [
                "Step 1...",
                "Step 2...",
                "Step 3..."
              ],
              "risk_flags": [
                "Risk 1...",
                "Risk 2..."
              ]
            }
            
            - summary: must be a non-empty string
            - next_steps: must be a non-empty array of strings
            - risk_flags: must be an array of strings (can be empty if no risks)
            """;

    public OnboardingService(ChatClient.Builder builder, ObjectMapper objectMapper) {
        this.chatClient = builder.build();
        this.objectMapper = objectMapper;
    }

    public OnboardingDocumentResponse generateOnboardingSummary(ClientProfile profile) {
        int maxRetries = 3;
        int attempt = 0;

        while (attempt < maxRetries) {
            try {
                attempt++;
                log.info("Attempt {} of {}", attempt, maxRetries);

                Map<String, Object> variables = Map.of(
                        "client_name", profile.getClientName(),
                        "industry",    profile.getIndustry(),
                        "services",    String.join(", ", profile.getServices()),
                        "region",      profile.getRegion(),
                        "tier",        profile.getTier()
                );

                PromptTemplate promptTemplate = new PromptTemplate(ONBOARDING_TEMPLATE);
                Prompt prompt = promptTemplate.create(variables);

                long startTime = System.currentTimeMillis();
                String rawResponse = chatClient.prompt(prompt).call().content();
                long responseTime = System.currentTimeMillis() - startTime;

                log.info("Response time: {} ms", responseTime);
                log.info("Prompt: {}", prompt.getContents());
                log.debug("Raw response: {}", rawResponse);

                return parseResponse(rawResponse);

            } catch (RuntimeException e) {
                log.warn("Attempt {} failed: {}", attempt, e.getMessage());
                if (attempt >= maxRetries) {
                    log.error("All {} attempts failed for client: {}", maxRetries, profile.getClientName());
                    throw e;
                }
            }
        }
        throw new RuntimeException("Failed after " + maxRetries + " attempts");
    }

    private OnboardingDocumentResponse parseResponse(String rawResponse) {
        try {
            String cleaned = rawResponse
                    .replaceAll("```json", "")
                    .replaceAll("```", "")
                    .trim();

            OnboardingDocumentResponse response =
                    objectMapper.readValue(cleaned, OnboardingDocumentResponse.class);

            validateResponse(response, rawResponse);

            return response;

        } catch (JsonProcessingException e) {
            log.error("Failed to parse AI response as JSON: {}", rawResponse);
            log.error("Parse error: {}", e.getMessage());
            throw new RuntimeException("AI returned invalid JSON. Raw response: " + rawResponse);
        }
    }

    private void validateResponse(OnboardingDocumentResponse response, String raw) {
        if (response.getSummary() == null || response.getSummary().isBlank()) {
            log.warn("Missing 'summary' field in response: {}", raw);
            throw new RuntimeException("AI response missing required field: summary");
        }
        if (response.getNextSteps() == null || response.getNextSteps().isEmpty()) {
            log.warn("Missing or empty 'next_steps' in response: {}", raw);
            throw new RuntimeException("AI response missing required field: next_steps");
        }
        if (response.getRiskFlags() == null) {
            log.warn("Missing 'risk_flags' in response, defaulting to empty list");
            response.setRiskFlags(List.of());
        }
    }
}