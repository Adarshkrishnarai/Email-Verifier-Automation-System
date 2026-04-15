package com.emailverifier.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "email_verification_log")
public class EmailVerificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String formatStatus; // Valid, Invalid

    @Column(nullable = false)
    private String domainStatus; // Valid, Invalid

    @Column(nullable = false)
    private String riskLevel; // Low, Medium, High

    @Column(length = 500)
    private String reason; // Explanation of risk or invalidity

    @Column(columnDefinition = "TEXT")
    private String claudeAnalysis; // AI Explanation

    @CreationTimestamp
    private LocalDateTime createdAt;
}
