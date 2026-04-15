package com.emailverifier.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ValidationResponse {
    private String email;
    private String formatStatus;
    private String domainStatus;
    private String riskLevel;
    private String reason;
    private String claudeAnalysis;
}
