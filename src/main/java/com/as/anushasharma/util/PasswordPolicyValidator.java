package com.as.anushasharma.util;

import com.as.anushasharma.entity.PasswordPolicy;
import com.as.anushasharma.exception.UserManagementException;
import com.as.anushasharma.repository.PasswordPolicyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class PasswordPolicyValidator {

    private final PasswordPolicyRepository passwordPolicyRepository;

    public void enforce(String password, String email) throws UserManagementException {
        Optional<PasswordPolicy> optionalPolicy = passwordPolicyRepository.findById(Constants.PASSWORD_POLICY_ID);

        // no policy has been created through the API yet, so there are no rules to check
        if (optionalPolicy.isEmpty()) {
            log.warn("No password policy has been created yet. Password rules were not checked.");
            return;
        }

        PasswordPolicy policy = optionalPolicy.get();

        if (password == null || password.length() < policy.getMinLength()) {
            throw GenericExceptions.passwordTooShort(policy.getMinLength());
        }

        if (password.length() > policy.getMaxLength()) {
            throw GenericExceptions.passwordTooLong(policy.getMaxLength());
        }

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isWhitespace(c)) {
                if (!policy.isAllowWhitespace()) {
                    throw GenericExceptions.passwordContainsWhitespace();
                }
                continue;
            }
            if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else if (!Character.isLetterOrDigit(c)) {
                hasSpecial = true;
            }
        }

        if (policy.isRequireUppercase() && !hasUpper) {
            throw GenericExceptions.passwordMissingUppercase();
        }
        if (policy.isRequireLowercase() && !hasLower) {
            throw GenericExceptions.passwordMissingLowercase();
        }
        if (policy.isRequireDigit() && !hasDigit) {
            throw GenericExceptions.passwordMissingDigit();
        }
        if (policy.isRequireSpecialCharacter() && !hasSpecial) {
            throw GenericExceptions.passwordMissingSpecialCharacter();
        }

        if (policy.isBlockEmailName() && email != null) {
            int atIndex = email.indexOf('@');
            String emailPart = (atIndex > 0 ? email.substring(0, atIndex) : email).toLowerCase(Locale.ROOT);

            if (emailPart.length() >= policy.getMinEmailNameLength()
                    && password.toLowerCase(Locale.ROOT).contains(emailPart)) {
                throw GenericExceptions.passwordContainsEmail();
            }
        }
    }
}