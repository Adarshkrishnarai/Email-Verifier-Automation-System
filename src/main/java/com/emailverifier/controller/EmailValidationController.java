package com.emailverifier.controller;

import com.emailverifier.dto.ValidationRequest;
import com.emailverifier.dto.ValidationResponse;
import com.emailverifier.model.EmailVerificationLog;
import com.emailverifier.service.EmailValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class EmailValidationController {

    private final EmailValidationService emailValidationService;

    @PostMapping("/validateEmail")
    public ResponseEntity<ValidationResponse> validateEmail(@RequestBody ValidationRequest request) {
        try {
            ValidationResponse response = emailValidationService.validate(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<EmailVerificationLog>> getHistory() {
        return ResponseEntity.ok(emailValidationService.getHistory());
    }

    @PostMapping("/bulkValidate")
    public ResponseEntity<List<ValidationResponse>> bulkValidate(
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file,
            @RequestParam(value = "useClaude", defaultValue = "false") boolean useClaude) {
        try {
            List<ValidationResponse> responses = emailValidationService.validateBulk(file, useClaude);
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
