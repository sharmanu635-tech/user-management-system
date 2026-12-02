package com.as.anushasharma.service.Impl;

import com.as.anushasharma.service.Interfaces.EmailService;
import com.as.anushasharma.util.Constants;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private static final String RESET_PASSWORD_TEMPLATE = "email/reset-password";
    private static final String RESET_PASSWORD_SUBJECT = "Reset your password";

    private static final String SET_PASSWORD_TEMPLATE = "email/set-password";
    private static final String SET_PASSWORD_SUBJECT = "Your account has been created - set your password";

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.mail.from}")
    private String fromAddress;

    @Value("${app.mail.from-name}")
    private String fromName;

    @Value("${app.frontend.reset-password-url}")
    private String resetPasswordUrl;

    @Async
    @Override
    public void sendPasswordResetEmail(String toEmail, String recipientName, String resetToken) {
        sendTemplateEmail(toEmail, RESET_PASSWORD_SUBJECT, RESET_PASSWORD_TEMPLATE, recipientName, resetToken,
                Constants.PASSWORD_RESET_TOKEN_EXPIRY_MINUTES);
    }

    @Async
    @Override
    public void sendAccountSetupEmail(String toEmail, String recipientName, String setupToken, int expiryMinutes) {
        sendTemplateEmail(toEmail, SET_PASSWORD_SUBJECT, SET_PASSWORD_TEMPLATE, recipientName, setupToken,
                expiryMinutes);
    }

    private void sendTemplateEmail(String toEmail, String subject, String template, String recipientName,
                                   String token, int expiryMinutes) {
        try {
            String link = UriComponentsBuilder.fromUriString(resetPasswordUrl)
                    .queryParam("token", token)
                    .build()
                    .toUriString();

            Context context = new Context();
            context.setVariable("name", recipientName != null ? recipientName : "there");
            context.setVariable("resetLink", link);
            context.setVariable("expiryMinutes", expiryMinutes);
            context.setVariable("expiryText", formatDuration(expiryMinutes));

            String htmlBody = templateEngine.process(template, context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, StandardCharsets.UTF_8.name());
            helper.setFrom(fromAddress, fromName);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);

            mailSender.send(message);
            log.info("Email '{}' sent to {}", subject, toEmail);
        } catch (Exception e) {
            log.error("Failed to send email '{}' to {}", subject, toEmail, e);
        }
    }

    private String formatDuration(int minutes) {
        if (minutes >= 60 && minutes % 60 == 0) {
            int hours = minutes / 60;
            return hours + (hours == 1 ? " hour" : " hours");
        }
        return minutes + (minutes == 1 ? " minute" : " minutes");
    }
}