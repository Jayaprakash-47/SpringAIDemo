package org.example.springaionboardingservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OnboardingDocumentResponse {

    private String summary;

    @JsonProperty("next_steps")
    private List<String> nextSteps;

    @JsonProperty("risk_flags")
    private List<String> riskFlags;
}