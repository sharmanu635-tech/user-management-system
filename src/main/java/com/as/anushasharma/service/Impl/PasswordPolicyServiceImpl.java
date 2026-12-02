package com.as.anushasharma.service.Impl;

import com.as.anushasharma.entity.PasswordPolicy;
import com.as.anushasharma.exception.UserManagementException;
import com.as.anushasharma.mapper.PasswordPolicyMapper;
import com.as.anushasharma.payload.PasswordPolicyRequestDTO;
import com.as.anushasharma.payload.PasswordPolicyResponseDTO;
import com.as.anushasharma.repository.PasswordPolicyRepository;
import com.as.anushasharma.service.Interfaces.PasswordPolicyService;
import com.as.anushasharma.util.Constants;
import com.as.anushasharma.util.GenericExceptions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PasswordPolicyServiceImpl implements PasswordPolicyService {

    private final PasswordPolicyRepository passwordPolicyRepository;
    private final PasswordPolicyMapper passwordPolicyMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PasswordPolicyResponseDTO createPasswordPolicy(PasswordPolicyRequestDTO requestDTO)
            throws UserManagementException {

        if (passwordPolicyRepository.existsById(Constants.PASSWORD_POLICY_ID)) {
            throw GenericExceptions.passwordPolicyAlreadyExists();
        }

        validateRules(requestDTO);

        PasswordPolicy policy = passwordPolicyMapper.toEntity(requestDTO);
        policy.setId(Constants.PASSWORD_POLICY_ID);
        PasswordPolicy saved = passwordPolicyRepository.save(policy);

        return passwordPolicyMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PasswordPolicyResponseDTO getPasswordPolicy() throws UserManagementException {
        return passwordPolicyMapper.toResponse(findPolicyOrThrow());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PasswordPolicyResponseDTO updatePasswordPolicy(PasswordPolicyRequestDTO requestDTO)
            throws UserManagementException {

        PasswordPolicy policy = findPolicyOrThrow();

        validateRules(requestDTO);

        passwordPolicyMapper.updateEntity(requestDTO, policy);
        PasswordPolicy saved = passwordPolicyRepository.save(policy);

        return passwordPolicyMapper.toResponse(saved);
    }

    private void validateRules(PasswordPolicyRequestDTO dto) throws UserManagementException {
        if (dto.getMinLength() > dto.getMaxLength()) {
            throw GenericExceptions.passwordPolicyMinExceedsMax(dto.getMinLength(), dto.getMaxLength());
        }

        int requiredTypes = countRequiredTypes(dto);
        if (dto.getMinLength() < requiredTypes) {
            throw GenericExceptions.passwordPolicyMinTooShort(dto.getMinLength(), requiredTypes);
        }
    }

    private int countRequiredTypes(PasswordPolicyRequestDTO dto) {
        int count = 0;
        if (Boolean.TRUE.equals(dto.getRequireUppercase())) {
            count++;
        }
        if (Boolean.TRUE.equals(dto.getRequireLowercase())) {
            count++;
        }
        if (Boolean.TRUE.equals(dto.getRequireDigit())) {
            count++;
        }
        if (Boolean.TRUE.equals(dto.getRequireSpecialCharacter())) {
            count++;
        }
        return count;
    }

    private PasswordPolicy findPolicyOrThrow() throws UserManagementException {
        return passwordPolicyRepository.findById(Constants.PASSWORD_POLICY_ID)
                .orElseThrow(GenericExceptions::passwordPolicyNotFound);
    }
}