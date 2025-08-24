package com.healthcare.HealthCare.service;

import com.healthcare.HealthCare.model.Alert;
import com.healthcare.HealthCare.model.VitalSigns;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class WebSocketService {
    private static final Logger logger = LoggerFactory.getLogger(WebSocketService.class);

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public void sendVitalSignsUpdate(VitalSigns vitalSigns) {
        try {
            messagingTemplate.convertAndSend("/topic/vitalsigns", vitalSigns);
            logger.debug("Vital signs update sent via WebSocket for patient: {}",
                    vitalSigns.getPatient().getPatientId());
        } catch (Exception e) {
            logger.error("Failed to send vital signs update via WebSocket", e);
        }
    }

    public void sendAlertUpdate(Alert alert) {
        try {
            messagingTemplate.convertAndSend("/topic/alerts", alert);
            logger.info("Alert sent via WebSocket for patient: {}",
                    alert.getPatient().getPatientId());
        } catch (Exception e) {
            logger.error("Failed to send alert via WebSocket", e);
        }
    }

    public void sendPatientUpdate(String patientId, Object data) {
        try {
            messagingTemplate.convertAndSend("/topic/patient/" + patientId, data);
        } catch (Exception e) {
            logger.error("Failed to send patient update via WebSocket", e);
        }
    }
}
