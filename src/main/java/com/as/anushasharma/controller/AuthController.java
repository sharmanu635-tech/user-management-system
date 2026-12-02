package com.as.anushasharma.controller;

import com.as.anushasharma.exception.UserManagementException;
import com.as.anushasharma.payload.ChangePasswordRequestDTO;
import com.as.anushasharma.payload.ForgotPasswordRequestDTO;
import com.as.anushasharma.payload.LoginRequestDTO;
import com.as.anushasharma.payload.LoginResponseDTO;
import com.as.anushasharma.payload.ResetPasswordRequestDTO;
import com.as.anushasharma.payload.UserManagementResponse;
import com.as.anushasharma.service.Interfaces.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<UserManagementResponse<LoginResponseDTO>> login(
            @Valid @RequestBody LoginRequestDTO requestDTO) throws UserManagementException {
        LoginResponseDTO response = authService.login(requestDTO);
        return ResponseEntity.ok(UserManagementResponse.successResponse("LOGIN_SUCCESS", response));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<UserManagementResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequestDTO requestDTO) throws UserManagementException {
        authService.forgotPassword(requestDTO);
        return ResponseEntity.ok(UserManagementResponse.successResponse("PASSWORD_RESET_EMAIL_SENT", null));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<UserManagementResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequestDTO requestDTO) throws UserManagementException {
        authService.resetPassword(requestDTO);
        return ResponseEntity.ok(UserManagementResponse.successResponse("PASSWORD_RESET_SUCCESS", null));
    }

    @PostMapping("/change-password")
    public ResponseEntity<UserManagementResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequestDTO requestDTO) throws UserManagementException {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        authService.changePassword(email, requestDTO);
        return ResponseEntity.ok(UserManagementResponse.successResponse("PASSWORD_CHANGED", null));
    }
}