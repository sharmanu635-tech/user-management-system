package com.as.anushasharma.controller;

import com.as.anushasharma.exception.UserManagementException;
import com.as.anushasharma.payload.PasswordPolicyRequestDTO;
import com.as.anushasharma.payload.PasswordPolicyResponseDTO;
import com.as.anushasharma.payload.UserManagementResponse;
import com.as.anushasharma.service.Interfaces.PasswordPolicyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/password-policy")
@RequiredArgsConstructor
public class PasswordPolicyController {

    private final PasswordPolicyService passwordPolicyService;

    @PostMapping
    @PreAuthorize("hasAuthority('PER_CREATE_PASSWORD_POLICY')")
    public ResponseEntity<UserManagementResponse<PasswordPolicyResponseDTO>> createPasswordPolicy(
            @Valid @RequestBody PasswordPolicyRequestDTO requestDTO) throws UserManagementException {
        PasswordPolicyResponseDTO created = passwordPolicyService.createPasswordPolicy(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UserManagementResponse.successResponse("PASSWORD_POLICY_CREATED", created));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PER_VIEW_PASSWORD_POLICY')")
    public ResponseEntity<UserManagementResponse<PasswordPolicyResponseDTO>> getPasswordPolicy()
            throws UserManagementException {
        PasswordPolicyResponseDTO policy = passwordPolicyService.getPasswordPolicy();
        return ResponseEntity.ok(UserManagementResponse.successResponse("PASSWORD_POLICY_FETCHED", policy));
    }

    @PutMapping
    @PreAuthorize("hasAuthority('PER_UPDATE_PASSWORD_POLICY')")
    public ResponseEntity<UserManagementResponse<PasswordPolicyResponseDTO>> updatePasswordPolicy(
            @Valid @RequestBody PasswordPolicyRequestDTO requestDTO) throws UserManagementException {
        PasswordPolicyResponseDTO updated = passwordPolicyService.updatePasswordPolicy(requestDTO);
        return ResponseEntity.ok(UserManagementResponse.successResponse("PASSWORD_POLICY_UPDATED", updated));
    }
}