package com.healthcare.HealthCare.controller;


import com.healthcare.HealthCare.model.Alert;
import com.healthcare.HealthCare.model.Patient;
import com.healthcare.HealthCare.model.VitalSigns;
import com.healthcare.HealthCare.service.AlertService;
import com.healthcare.HealthCare.service.KafkaProducerService;
import com.healthcare.HealthCare.service.PatientService;
import com.healthcare.HealthCare.service.VitalSignsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired
    private PatientService patientService;

    @Autowired
    private VitalSignsService vitalSignsService;

    @Autowired
    private AlertService alertService;

    @Autowired
    private KafkaProducerService kafkaProducer;

    // Patient endpoints
    @GetMapping("/patients")
    public List<Patient> getAllPatients() {
        return patientService.getAllPatients();
    }

    @GetMapping("/patients/{patientId}")
    public ResponseEntity<Patient> getPatient(@PathVariable String patientId) {
        Optional<Patient> patient = patientService.getPatientByPatientId(patientId);
        return patient.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/patients")
    public Patient createPatient(@RequestBody Patient patient) {
        return patientService.savePatient(patient);
    }

    // Vital signs endpoints
    @GetMapping("/patients/{patientId}/vitals")
    public List<VitalSigns> getPatientVitalSigns(@PathVariable String patientId) {
        return vitalSignsService.getVitalSignsByPatientId(patientId);
    }

    @PostMapping("/patients/{patientId}/vitals")
    public ResponseEntity<VitalSigns> addVitalSigns(@PathVariable String patientId,
                                                    @RequestBody VitalSigns vitalSigns) {
        Optional<Patient> patient = patientService.getPatientByPatientId(patientId);
        if (patient.isPresent()) {
            vitalSigns.setPatient(patient.get());
            vitalSigns.setTimestamp(LocalDateTime.now());

            // Publish to Kafka for real-time processing
            kafkaProducer.publishVitalSigns(vitalSigns);

            return ResponseEntity.ok(vitalSigns);
        }
        return ResponseEntity.notFound().build();
    }

    // Alert endpoints
    @GetMapping("/alerts")
    public List<Alert> getAllAlerts() {
        return alertService.getUnacknowledgedAlerts();
    }

    @GetMapping("/alerts/critical")
    public List<Alert> getCriticalAlerts() {
        return alertService.getCriticalAlerts();
    }

    @GetMapping("/patients/{patientId}/alerts")
    public List<Alert> getPatientAlerts(@PathVariable String patientId) {
        return alertService.getAlertsByPatientId(patientId);
    }

    @PutMapping("/alerts/{alertId}/acknowledge")
    public ResponseEntity<Alert> acknowledgeAlert(@PathVariable Long alertId,
                                                  @RequestParam String acknowledgedBy) {
        Alert alert = alertService.acknowledgeAlert(alertId, acknowledgedBy);
        if (alert != null) {
            return ResponseEntity.ok(alert);
        }
        return ResponseEntity.notFound().build();
    }
}