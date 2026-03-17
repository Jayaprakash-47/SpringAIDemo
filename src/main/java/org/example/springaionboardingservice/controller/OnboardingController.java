package org.example.springaionboardingservice.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.springaionboardingservice.dto.OnboardingDocumentResponse;
import org.example.springaionboardingservice.entity.ClientProfile;
import org.example.springaionboardingservice.services.OnboardingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/onboarding")
@Slf4j
public class OnboardingController {

    private final OnboardingService onboardingService;

    public OnboardingController(OnboardingService onboardingService) {
        this.onboardingService = onboardingService;
    }

    @PostMapping("/summary")
    public OnboardingDocumentResponse getSummary(@RequestBody ClientProfile profile) {
        log.info("Received onboarding request for: {}", profile.getClientName());
        return onboardingService.generateOnboardingSummary(profile);
    }

    @PostMapping("/generate")
    public ResponseEntity<OnboardingDocumentResponse> generate(@RequestBody ClientProfile profile) {
        log.info("Generating onboarding document for: {}", profile.getClientName());
        return ResponseEntity.ok(onboardingService.generateOnboardingSummary(profile));
    }
}