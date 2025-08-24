package com.healthcare.HealthCare.service;

import com.healthcare.HealthCare.dto.VitalSignsDTO;
import com.healthcare.HealthCare.model.VitalSigns;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {
    private static final Logger logger = LoggerFactory.getLogger(KafkaProducerService.class);
    private static final String TOPIC = "vital-signs";

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public void publishVitalSigns(VitalSigns vitalSigns) {
        try {
            kafkaTemplate.send(TOPIC, vitalSigns.getPatient().getPatientId(), vitalSigns);
            logger.info("Vital signs published for patient: {}", vitalSigns.getPatient().getPatientId());
        } catch (Exception e) {
            logger.error("Failed to publish vital signs for patient: {}",
                    vitalSigns.getPatient().getPatientId(), e);
        }
    }
}