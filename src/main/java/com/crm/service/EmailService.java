package com.crm.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${crm.manager.email}")
    private String managerEmail;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    public EmailService() {
        // no-op constructor
    }
    @Async
    public void sendSimpleEmail(String to, String subject, String text) {
        System.out.println("📧 Attempting to send email:");
        System.out.println("From: " + fromEmail);
        System.out.println("To: " + to);
        System.out.println("Subject: " + subject);
        
        // Log email to file for manual sending or automation tool integration
        logEmailToFile(to, subject, text);
        
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
            System.out.println("✅ Email sent successfully to: " + to);
        } catch (Exception ex) {
            System.err.println("❌ Failed to send email via SMTP to " + to);
            System.err.println("Error: " + ex.getMessage());
            System.out.println("💾 Email saved to emails_to_send.txt for manual processing");
        }
    }
    
    private void logEmailToFile(String to, String subject, String text) {
        try {
            String timestamp = java.time.LocalDateTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String emailLog = String.format("""
                
                ================================================================================
                TIMESTAMP: %s
                TO: %s
                SUBJECT: %s
                --------------------------------------------------------------------------------
                %s
                ================================================================================
                
                """, timestamp, to, subject, text);
            
            java.nio.file.Files.write(
                java.nio.file.Paths.get("emails_to_send.txt"),
                emailLog.getBytes(),
                java.nio.file.StandardOpenOption.CREATE,
                java.nio.file.StandardOpenOption.APPEND
            );
            System.out.println("📝 Email logged to emails_to_send.txt");
        } catch (Exception e) {
            System.err.println("Failed to log email: " + e.getMessage());
        }
    }
}
