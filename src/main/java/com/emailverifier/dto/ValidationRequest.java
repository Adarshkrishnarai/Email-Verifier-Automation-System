package com.emailverifier.dto;

import lombok.Data;

@Data
public class ValidationRequest {
    private String email;
    private boolean useClaude; // Flag to determine if we should call Claude API
}
