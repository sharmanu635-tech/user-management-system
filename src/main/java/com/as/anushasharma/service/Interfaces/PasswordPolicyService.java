package com.as.anushasharma.service.Interfaces;

import com.as.anushasharma.exception.UserManagementException;
import com.as.anushasharma.payload.PasswordPolicyRequestDTO;
import com.as.anushasharma.payload.PasswordPolicyResponseDTO;

public interface PasswordPolicyService {

    PasswordPolicyResponseDTO createPasswordPolicy(PasswordPolicyRequestDTO requestDTO)
            throws UserManagementException;

    PasswordPolicyResponseDTO getPasswordPolicy() throws UserManagementException;

    PasswordPolicyResponseDTO updatePasswordPolicy(PasswordPolicyRequestDTO requestDTO)
            throws UserManagementException;
}