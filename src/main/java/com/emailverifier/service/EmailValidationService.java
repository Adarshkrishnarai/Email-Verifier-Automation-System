package com.emailverifier.service;

import com.emailverifier.dto.ValidationRequest;
import com.emailverifier.dto.ValidationResponse;
import com.emailverifier.model.EmailVerificationLog;
import com.emailverifier.repository.EmailVerificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class EmailValidationService {

    private final EmailVerificationRepository repository;
    private final ClaudeApiService claudeApiService;

    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@(.+)$";
    private static final Pattern PATTERN = Pattern.compile(EMAIL_REGEX);

    // Some common disposable domains
    private static final List<String> DISPOSABLE_DOMAINS = Arrays.asList(
            "tempmail.com", "10minutemail.com", "yopmail.com", "guerrillamail.com", "mailinator.com"
    );

    // Some common role-based prefixes
    private static final List<String> ROLE_BASED_PREFIXES = Arrays.asList(
            "admin", "support", "info", "sales", "contact", "marketing", "billing", "help"
    );

    public ValidationResponse validate(ValidationRequest request) {
        String email = request.getEmail() == null ? "" : request.getEmail().trim().toLowerCase();
        
        String formatStatus = "Valid";
        String domainStatus = "Valid";
        String riskLevel = "Low";
        String reason = "Email appears clean and safe.";
        String domain = "";

        // 1. Regex check
        if (!PATTERN.matcher(email).matches()) {
            formatStatus = "Invalid";
            domainStatus = "Invalid";
            riskLevel = "High";
            reason = "Invalid email format.";
        } else {
            // Extract domain and local part
            String[] parts = email.split("@");
            String localPart = parts[0];
            domain = parts[1];

            // 2. Risk Detection: Disposable Email
            if (DISPOSABLE_DOMAINS.contains(domain)) {
                riskLevel = "High";
                reason = "Disposable email detected.";
            } 
            // 3. Risk Detection: Role-Based Email
            else if (ROLE_BASED_PREFIXES.contains(localPart)) {
                riskLevel = "Medium";
                reason = "Role-based email detected. Engagement might be low.";
            }
            // 4. Risk Detection: Suspicious numbers or length
            else if (localPart.matches(".*\\d{5,}.*") || localPart.length() > 20) {
                riskLevel = "Medium";
                reason = "Suspicious pattern (too many numbers or too long).";
            }
            // Optional: DNS check for valid domain (simplified to just check if it contains a dot)
            if (!domain.contains(".")) {
                 domainStatus = "Invalid";
                 riskLevel = "High";
                 reason = "Invalid domain format.";
            }
        }

        // 5. Ask Claude API if requested
        String claudeAnalysis = null;
        if (request.isUseClaude()) {
            claudeAnalysis = claudeApiService.analyzeRisk(email, riskLevel, reason);
        }

        // 6. Save to DB
        EmailVerificationLog log = new EmailVerificationLog();
        log.setEmail(email);
        log.setFormatStatus(formatStatus);
        log.setDomainStatus(domainStatus);
        log.setRiskLevel(riskLevel);
        log.setReason(reason);
        log.setClaudeAnalysis(claudeAnalysis);
        
        repository.save(log);

        // 7. Return Response
        return ValidationResponse.builder()
                .email(email)
                .formatStatus(formatStatus)
                .domainStatus(domainStatus)
                .riskLevel(riskLevel)
                .reason(reason)
                .claudeAnalysis(claudeAnalysis)
                .build();
    }
    
    public List<EmailVerificationLog> getHistory() {
        return repository.findAll();
    }

    public List<ValidationResponse> validateBulk(org.springframework.web.multipart.MultipartFile file, boolean useClaude) throws java.io.IOException {
        List<ValidationResponse> responses = new java.util.ArrayList<>();
        try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(file.getInputStream(), java.nio.charset.StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                String email = line.trim();
                // Basic check to avoid parsing empty lines or headers like "email" strictly
                if (!email.isEmpty() && email.contains("@")) {
                    ValidationRequest req = new ValidationRequest();
                    req.setEmail(email);
                    req.setUseClaude(useClaude);
                    responses.add(validate(req));
                }
            }
        }
        return responses;
    }
}

