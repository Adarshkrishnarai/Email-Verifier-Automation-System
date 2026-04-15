package com.emailverifier;

import com.emailverifier.dto.ValidationRequest;
import com.emailverifier.dto.ValidationResponse;
import com.emailverifier.repository.EmailVerificationRepository;
import com.emailverifier.service.ClaudeApiService;
import com.emailverifier.service.EmailValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class EmailValidationServiceTest {

    private EmailValidationService service;
    private EmailVerificationRepository repository;
    private ClaudeApiService claudeApiService;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(EmailVerificationRepository.class);
        claudeApiService = Mockito.mock(ClaudeApiService.class);
        service = new EmailValidationService(repository, claudeApiService);
    }

    @Test
    void testValidEmail() {
        ValidationRequest request = new ValidationRequest();
        request.setEmail("john.doe@gmail.com");
        
        when(repository.save(any())).thenReturn(null);

        ValidationResponse response = service.validate(request);
        
        assertEquals("Valid", response.getFormatStatus());
        assertEquals("Valid", response.getDomainStatus());
        assertEquals("Low", response.getRiskLevel());
    }

    @Test
    void testInvalidFormat() {
        ValidationRequest request = new ValidationRequest();
        request.setEmail("john.doe.gmail.com"); // missing @
        
        ValidationResponse response = service.validate(request);
        
        assertEquals("Invalid", response.getFormatStatus());
        assertEquals("High", response.getRiskLevel());
    }

    @Test
    void testDisposableEmail() {
        ValidationRequest request = new ValidationRequest();
        request.setEmail("user123@tempmail.com");
        
        ValidationResponse response = service.validate(request);
        
        assertEquals("Valid", response.getFormatStatus()); // Format is valid
        assertEquals("High", response.getRiskLevel());
        assertEquals("Disposable email detected.", response.getReason());
    }

    @Test
    void testRoleBasedEmail() {
        ValidationRequest request = new ValidationRequest();
        request.setEmail("admin@company.com");
        
        ValidationResponse response = service.validate(request);
        
        assertEquals("Medium", response.getRiskLevel());
        assertEquals("Role-based email detected. Engagement might be low.", response.getReason());
    }
}
