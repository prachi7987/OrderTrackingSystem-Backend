package com.order.app.utils;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    // 🔹 OTP Email (HTML)
    public void sendOtpEmail(String to, String otp) {
        String subject = "Your OTP Code";

        String body = """
                <div style="font-family: Arial; padding: 20px;">
                    <h2>🔐 OTP Verification</h2>
                    <p>Your OTP is:</p>
                    <h1 style="color: blue;">%s</h1>
                    <p>This OTP will expire in 5 minutes.</p>
                </div>
                """.formatted(otp);

        sendHtmlEmail(to, subject, body);
    }

    // 🔹 Generic Email
    public void sendEmail(String to, String subject, String body) {
        sendHtmlEmail(to, subject, body);
    }

    // 🔹 Core HTML sender
    public void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);

            System.out.println("📧 Email sent to: " + to);

        } catch (MessagingException e) {
            System.err.println("❌ Email sending failed: " + e.getMessage());
            throw new RuntimeException("Failed to send email");
        }
    }
}