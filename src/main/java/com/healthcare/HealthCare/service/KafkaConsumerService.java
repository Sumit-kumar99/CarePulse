package com.healthcare.HealthCare.service;

import com.healthcare.HealthCare.model.VitalSigns;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

    @Service
    public class KafkaConsumerService {
        private static final Logger logger = LoggerFactory.getLogger(KafkaConsumerService.class);

        @Autowired
        private AnomalyDetectorService anomalyDetector;

        @Autowired
        private VitalSignsService vitalSignsService;

        @KafkaListener(topics = "vital-signs", groupId = "patient-monitoring-group")
        public void consumeVitalSigns(VitalSigns vitalSigns) {
            try {
                logger.info("Consumed vital signs for patient: {}", vitalSigns.getPatient().getPatientId());

                // Save vital signs to database
                vitalSignsService.saveVitalSigns(vitalSigns);

                // Check for anomalies
                anomalyDetector.analyzeVitalSigns(vitalSigns);

            } catch (Exception e) {
                logger.error("Failed to process vital signs for patient: {}",
                        vitalSigns.getPatient().getPatientId(), e);
            }
        }
    }
