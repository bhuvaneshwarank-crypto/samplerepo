package org.example.lcma.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;


@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendPasswordResetEmail(String toEmail, String resetToken) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Password Reset Request");
        message.setText("To reset your password, use this token: http://localhost:5173/reset-password/" + resetToken + "?email=" + toEmail +
                "\n\nThis token will expire in 5 minutes." +
                "\n\nIf you did not request a password reset, please ignore this email.");

        mailSender.send(message);
    }

    public void sendOtpEmail(String toEmail, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Your OTP Code");
        message.setText("Your One-Time Password (OTP) for MTL is: " + otp +
                "\n\nThis code will expire in 5 minutes." +
                "\n\nIf you did not request this code, please ignore this email.");

        mailSender.send(message);
    }

    public void sendWelcomeEmail(String toEmail) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Welcome to MTL");
        message.setText("Thank you for registering with MTL." +
                "\n\nYou can now log in to your account and start using our services.");

        mailSender.send(message);
    }
}