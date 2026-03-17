package org.example.springaionboardingservice.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientProfile {
    private String clientName;
    private String industry;
    private List<String> services;
    private String region;
    private String tier;
}