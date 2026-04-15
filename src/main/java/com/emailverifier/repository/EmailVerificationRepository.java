package com.emailverifier.repository;

import com.emailverifier.model.EmailVerificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmailVerificationRepository extends JpaRepository<EmailVerificationLog, Long> {
}
