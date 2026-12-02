package com.as.anushasharma.service.Interfaces;

import com.as.anushasharma.exception.UserManagementException;
import com.as.anushasharma.payload.ChangePasswordRequestDTO;
import com.as.anushasharma.payload.ForgotPasswordRequestDTO;
import com.as.anushasharma.payload.LoginRequestDTO;
import com.as.anushasharma.payload.LoginResponseDTO;
import com.as.anushasharma.payload.ResetPasswordRequestDTO;

public interface AuthService {

    LoginResponseDTO login(LoginRequestDTO requestDTO) throws UserManagementException;

    void forgotPassword(ForgotPasswordRequestDTO requestDTO) throws UserManagementException;

    void resetPassword(ResetPasswordRequestDTO requestDTO) throws UserManagementException;

    void changePassword(String email, ChangePasswordRequestDTO requestDTO) throws UserManagementException;
}