package com.as.anushasharma.repository;

import com.as.anushasharma.entity.PasswordPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordPolicyRepository extends JpaRepository<PasswordPolicy, Integer> {
}