package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String from;

    public void sendVerificationOtp(String email, String otp) {
        // Naya log message add kiya gaya hai
        System.out.println("Attempting to send OTP to: " + email);
        
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

            helper.setTo(email);
            helper.setSubject("Your Email Verification OTP for BES");
            helper.setFrom(from);
            
            String content = String.format("""
                <div style="font-family: Arial, sans-serif; text-align: center; color: #333;">
                    <h2>Email Verification for BES</h2>
                    <p>Thank you for registering. Please use the following One-Time Password (OTP) to verify your email address.</p>
                    <p style="font-size: 24px; font-weight: bold; letter-spacing: 2px; color: #007bff;">%s</p>
                    <p>This OTP is valid for 10 minutes.</p>
                </div>
            """, otp);

            helper.setText(content, true);
            mailSender.send(mimeMessage);

            // Success message add kiya gaya hai
            System.out.println("OTP email sent successfully to: " + email);

        } catch (Exception e) {
            // Error ko detail mein print karein
            System.err.println("!!! FAILED to send OTP email to: " + email + " !!!");
            e.printStackTrace(); // Yeh aapko poora error batayega
        }
    }
}
