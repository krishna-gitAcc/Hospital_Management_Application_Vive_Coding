package com.hospital.notification.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    @Value("${mailgun.api-key}")
    private String apiKey;

    @Value("${mailgun.domain}")
    private String domain;

    @Value("${mailgun.from-email}")
    private String fromEmail;

    public void sendEmail(String to, String subject, String body) {
        // In production, use Mailgun API
        // For now, log the email
        log.info("Sending email to: {}, Subject: {}, Body: {}", to, subject, body);

        // TODO: Implement Mailgun API call
        // MailgunClient mailgun = MailgunClient.config(apiKey, domain);
        // mailgun.sendMessage(fromEmail, to, subject, body);
    }

    public void sendTemplatedEmail(String to, String template, Map<String, Object> data) {
        String body = processTemplate(template, data);
        String subject = getSubjectForTemplate(template);
        sendEmail(to, subject, body);
    }

    private String processTemplate(String template, Map<String, Object> data) {
        // Simple template processing
        String body = getTemplateBody(template);
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            body = body.replace("{{" + entry.getKey() + "}}", String.valueOf(entry.getValue()));
        }
        return body;
    }

    private String getTemplateBody(String template) {
        return switch (template) {
            case "APPOINTMENT_CONFIRMATION" ->
                "Dear {{patientName}},\n\nYour appointment has been confirmed for {{appointmentDate}}.\n\nThank you!";
            case "INVOICE_GENERATED" ->
                "Dear {{patientName}},\n\nYour invoice for appointment {{appointmentId}} has been generated.\nAmount: {{amount}}\n\nThank you!";
            default -> "Notification from Hospital Management System";
        };
    }

    private String getSubjectForTemplate(String template) {
        return switch (template) {
            case "APPOINTMENT_CONFIRMATION" -> "Appointment Confirmation";
            case "INVOICE_GENERATED" -> "Invoice Generated";
            default -> "Notification from Hospital";
        };
    }
}

