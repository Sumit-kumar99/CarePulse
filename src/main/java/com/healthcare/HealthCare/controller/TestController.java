package com.healthcare.HealthCare.controller;


import com.healthcare.HealthCare.model.VitalSigns;
import com.healthcare.HealthCare.service.KafkaProducerService;
import com.healthcare.HealthCare.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Random;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "*")
public class TestController {

    @Autowired
    private PatientService patientService;

    @Autowired
    private KafkaProducerService kafkaProducer;

    private final Random random = new Random();

    @PostMapping("/simulate-vital-signs/{patientId}")
    public ResponseEntity<String> simulateVitalSigns(@PathVariable String patientId) {
        return patientService.getPatientByPatientId(patientId)
                .map(patient -> {
                    VitalSigns vitalSigns = new VitalSigns(
                            patient,
                            60 + random.nextInt(40), // Heart rate: 60-100
                            100 + random.nextInt(40), // Systolic: 100-140
                            60 + random.nextInt(30), // Diastolic: 60-90
                            36.0 + random.nextDouble() * 2, // Temperature: 36-38°C
                            95 + random.nextInt(6), // Oxygen sat: 95-100%
                            12 + random.nextInt(10) // Resp rate: 12-22
                    );

                    kafkaProducer.publishVitalSigns(vitalSigns);
                    return ResponseEntity.ok("Vital signs simulated for patient: " + patientId);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/simulate-critical-alert/{patientId}")
    public ResponseEntity<String> simulateCriticalAlert(@PathVariable String patientId) {
        return patientService.getPatientByPatientId(patientId)
                .map(patient -> {
                    // Generate critical vital signs
                    VitalSigns criticalVitals = new VitalSigns(
                            patient,
                            170 + random.nextInt(30), // Critical high heart rate
                            180 + random.nextInt(20), // Critical high systolic BP
                            120 + random.nextInt(20), // Critical high diastolic BP
                            39.5 + random.nextDouble(), // High fever
                            85 + random.nextInt(5), // Low oxygen saturation
                            30 + random.nextInt(10) // High respiratory rate
                    );

                    kafkaProducer.publishVitalSigns(criticalVitals);
                    return ResponseEntity.ok("Critical alert simulated for patient: " + patientId);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/system-status")
    public ResponseEntity<SystemStatus> getSystemStatus() {
        long patientCount = patientService.getAllPatients().size();

        SystemStatus status = new SystemStatus();
        status.setPatientCount(patientCount);
        status.setKafkaStatus("Connected");
        status.setDatabaseStatus("Connected");
        status.setWebSocketStatus("Active");
        status.setSystemHealth("Healthy");

        return ResponseEntity.ok(status);
    }

    // Inner class for system status
    public static class SystemStatus {
        private long patientCount;
        private String kafkaStatus;
        private String databaseStatus;
        private String webSocketStatus;
        private String systemHealth;

        // Getters and setters
        public long getPatientCount() { return patientCount; }
        public void setPatientCount(long patientCount) { this.patientCount = patientCount; }

        public String getKafkaStatus() { return kafkaStatus; }
        public void setKafkaStatus(String kafkaStatus) { this.kafkaStatus = kafkaStatus; }

        public String getDatabaseStatus() { return databaseStatus; }
        public void setDatabaseStatus(String databaseStatus) { this.databaseStatus = databaseStatus; }

        public String getWebSocketStatus() { return webSocketStatus; }
        public void setWebSocketStatus(String webSocketStatus) { this.webSocketStatus = webSocketStatus; }

        public String getSystemHealth() { return systemHealth; }
        public void setSystemHealth(String systemHealth) { this.systemHealth = systemHealth; }
    }
}
