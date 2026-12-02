package com.as.anushasharma.service.Interfaces;

public interface EmailService {

    void sendPasswordResetEmail(String toEmail, String recipientName, String resetToken);

    void sendAccountSetupEmail(String toEmail, String recipientName, String setupToken, int expiryMinutes);
}