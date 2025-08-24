package com.healthcare.HealthCare.service;

import com.healthcare.HealthCare.model.Alert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    public void sendAlertEmail(Alert alert) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo("mail@gmail.com"); // Configure recipient
            message.setSubject("PATIENT ALERT - " + alert.getSeverity() + " Priority");

            String emailBody = String.format(
                    "PATIENT ALERT\n\n" +
                            "Patient: %s %s (ID: %s)\n" +
                            "Room: %s\n" +
                            "Doctor: %s\n\n" +
                            "Alert Type: %s\n" +
                            "Severity: %s\n" +
                            "Message: %s\n" +
                            "Time: %s\n\n" +
                            "Please attend to the patient immediately.",
                    alert.getPatient().getFirstName(),
                    alert.getPatient().getLastName(),
                    alert.getPatient().getPatientId(),
                    alert.getPatient().getRoomNumber(),
                    alert.getPatient().getDoctorAssigned(),
                    alert.getAlertType(),
                    alert.getSeverity(),
                    alert.getMessage(),
                    alert.getTimestamp()
            );

            message.setText(emailBody);
            mailSender.send(message);

            logger.info("Alert email sent for patient: {}", alert.getPatient().getPatientId());
        } catch (Exception e) {
            logger.error("Failed to send alert email for patient: {}",
                    alert.getPatient().getPatientId(), e);
        }
    }
}