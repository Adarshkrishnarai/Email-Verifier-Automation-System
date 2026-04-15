package com.emailverifier.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ClaudeApiService {

    @Value("${claude.api.key}")
    private String apiKey;

    @Value("${claude.api.url}")
    private String apiUrl;

    @Value("${claude.api.version}")
    private String apiVersion;

    private final RestTemplate restTemplate = new RestTemplate();

    public String analyzeRisk(String email, String riskLevel, String reason) {
        if (apiKey == null || apiKey.isBlank() || apiKey.equals("YOUR_CLAUDE_API_KEY")) {
            return "Claude API key not configured.";
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-api-key", apiKey);
            headers.set("anthropic-version", apiVersion);

            String prompt = String.format("Analyze this email address structure and provide insights: '%s'. " +
                    "Our initial system marked it as %s risk due to: %s. " +
                    "Explain briefly if this email looks suspicious, disposable, or legitimate. " +
                    "Keep your response under 3 sentences.", email, riskLevel, reason);

            Map<String, Object> messageMap = new HashMap<>();
            messageMap.put("role", "user");
            messageMap.put("content", prompt);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "claude-3-haiku-20240307");
            requestBody.put("max_tokens", 100);
            requestBody.put("messages", Collections.singletonList(messageMap));

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(apiUrl, request, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                // Extracting the text content from the response
                List<Map<String, Object>> contentList = (List<Map<String, Object>>) response.getBody().get("content");
                if (contentList != null && !contentList.isEmpty()) {
                    return (String) contentList.get(0).get("text");
                }
            }
            return "Unable to parse Claude API response.";
        } catch (Exception e) {
            System.err.println("Error calling Claude API: " + e.getMessage());
            return "AI Analysis unavailable due to error: " + e.getMessage();
        }
    }
}
