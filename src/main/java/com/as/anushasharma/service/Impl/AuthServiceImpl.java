package com.as.anushasharma.service.Impl;

import com.as.anushasharma.entity.PasswordResetToken;
import com.as.anushasharma.entity.User;
import com.as.anushasharma.enums.UserStatusEnums;
import com.as.anushasharma.exception.UserManagementException;
import com.as.anushasharma.payload.ChangePasswordRequestDTO;
import com.as.anushasharma.payload.ForgotPasswordRequestDTO;
import com.as.anushasharma.payload.LoginRequestDTO;
import com.as.anushasharma.payload.LoginResponseDTO;
import com.as.anushasharma.payload.ResetPasswordRequestDTO;
import com.as.anushasharma.repository.PasswordResetTokenRepository;
import com.as.anushasharma.repository.UserRepository;
import com.as.anushasharma.service.Interfaces.AuthService;
import com.as.anushasharma.service.Interfaces.EmailService;
import com.as.anushasharma.util.Constants;
import com.as.anushasharma.util.GenericExceptions;
import com.as.anushasharma.util.JwtUtil;
import com.as.anushasharma.util.PasswordPolicyValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;
    private final PasswordPolicyValidator passwordPolicyValidator;

    @Override
    @Transactional
    public LoginResponseDTO login(LoginRequestDTO requestDTO) throws UserManagementException {
        User user = userRepository.findByEmail(requestDTO.getEmail())
                .orElseThrow(GenericExceptions::invalidCredentials);

        if (user.getStatus() == UserStatusEnums.SUSPENDED) {
            throw GenericExceptions.accountBlockedByAdmin();
        }

        if (user.getStatus() != UserStatusEnums.ACTIVE) {
            throw GenericExceptions.accountNotActive(user.getStatus());
        }

        if (user.getLockedAt() != null) {
            LocalDateTime unlockTime = user.getLockedAt().plusMinutes(Constants.LOCK_DURATION_MINUTES);
            LocalDateTime now = LocalDateTime.now();

            if (now.isBefore(unlockTime)) {
                long minutesRemaining = minutesUntil(now, unlockTime);
                throw GenericExceptions.accountLocked(minutesRemaining);
            } else {
                user.setLockedAt(null);
                user.setRemainingLoginAttempts(Constants.MAX_FAILED_LOGIN_ATTEMPTS);
            }
        }

        if (user.getRemainingLoginAttempts() <= 0) {
            user.setLockedAt(LocalDateTime.now());
            userRepository.save(user);
            throw GenericExceptions.accountLocked(Constants.LOCK_DURATION_MINUTES);
        }

        boolean passwordMatches = passwordEncoder.matches(requestDTO.getPassword(), user.getPassword());

        if (!passwordMatches) {
            int remaining = user.getRemainingLoginAttempts() - 1;
            user.setRemainingLoginAttempts(remaining);

            if (remaining <= 0) {
                user.setLockedAt(LocalDateTime.now());
                userRepository.save(user);
                throw GenericExceptions.accountLocked(Constants.LOCK_DURATION_MINUTES);
            }

            userRepository.save(user);
            throw GenericExceptions.invalidCredentials();
        }

        user.setRemainingLoginAttempts(Constants.MAX_FAILED_LOGIN_ATTEMPTS);
        user.setLockedAt(null);
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getEmail());

        return LoginResponseDTO.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .status(user.getStatus())
                .token(token)
                .build();
    }

    private long minutesUntil(LocalDateTime now, LocalDateTime unlockTime) {
        long secondsRemaining = Duration.between(now, unlockTime).getSeconds();
        long minutes = (secondsRemaining + 59) / 60;
        return Math.max(minutes, 1);
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequestDTO requestDTO) throws UserManagementException {
        Optional<User> optionalUser = userRepository.findByEmail(requestDTO.getEmail());

        if (optionalUser.isEmpty()) {
            return;
        }

        User user = optionalUser.get();

        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiresAt(LocalDateTime.now().plusMinutes(Constants.PASSWORD_RESET_TOKEN_EXPIRY_MINUTES))
                .used(false)
                .build();

        passwordResetTokenRepository.save(resetToken);

        String recipientName = user.getUserDetail() != null ? user.getUserDetail().getFirstName() : null;
        emailService.sendPasswordResetEmail(user.getEmail(), recipientName, token);
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequestDTO requestDTO) throws UserManagementException {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(requestDTO.getToken())
                .orElseThrow(GenericExceptions::invalidResetToken);

        if (resetToken.isUsed()) {
            throw GenericExceptions.resetTokenAlreadyUsed();
        }

        if (LocalDateTime.now().isAfter(resetToken.getExpiresAt())) {
            throw GenericExceptions.resetTokenExpired();
        }

        User user = resetToken.getUser();

        passwordPolicyValidator.enforce(requestDTO.getNewPassword(), user.getEmail());

        if (passwordEncoder.matches(requestDTO.getNewPassword(), user.getPassword())) {
            throw GenericExceptions.newPasswordSameAsCurrent();
        }

        user.setPassword(passwordEncoder.encode(requestDTO.getNewPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);
    }

    @Override
    @Transactional
    public void changePassword(String email, ChangePasswordRequestDTO requestDTO) throws UserManagementException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(GenericExceptions::invalidCredentials);

        boolean currentMatches = passwordEncoder.matches(requestDTO.getCurrentPassword(), user.getPassword());
        if (!currentMatches) {
            throw GenericExceptions.currentPasswordIncorrect();
        }

        passwordPolicyValidator.enforce(requestDTO.getNewPassword(), user.getEmail());

        if (requestDTO.getCurrentPassword().equals(requestDTO.getNewPassword())) {
            throw GenericExceptions.newPasswordSameAsCurrent();
        }

        user.setPassword(passwordEncoder.encode(requestDTO.getNewPassword()));
        userRepository.save(user);
    }
}