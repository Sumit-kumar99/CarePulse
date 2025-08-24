package com.healthcare.HealthCare.config;


import com.healthcare.HealthCare.model.Patient;
import com.healthcare.HealthCare.model.VitalSigns;
import com.healthcare.HealthCare.service.KafkaProducerService;
import com.healthcare.HealthCare.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private PatientService patientService;

    @Autowired
    private KafkaProducerService kafkaProducer;

    private final Random random = new Random();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(3);

    @Override
    public void run(String... args) throws Exception {
        // Initialize sample patients
        initializeSamplePatients();

        // Start simulating vital signs data every 10 seconds
        scheduler.scheduleAtFixedRate(this::simulateVitalSigns, 10, 10, TimeUnit.SECONDS);
    }

    private void initializeSamplePatients() {
        List<Patient> samplePatients = Arrays.asList(
                new Patient("John", "Doe", "P001", 45, "Male", "101", "Dr. Smith"),
                new Patient("Jane", "Johnson", "P002", 32, "Female", "102", "Dr. Johnson"),
                new Patient("Robert", "Wilson", "P003", 67, "Male", "103", "Dr. Brown"),
                new Patient("Maria", "Garcia", "P004", 54, "Female", "104", "Dr. Davis"),
                new Patient("David", "Miller", "P005", 28, "Male", "105", "Dr. Wilson")
        );

        for (Patient patient : samplePatients) {
            if (patientService.getPatientByPatientId(patient.getPatientId()).isEmpty()) {
                patientService.savePatient(patient);
                System.out.println("Initialized patient: " + patient.getFirstName() + " " + patient.getLastName());
            }
        }
    }


    @Scheduled(fixedRate = 60000, initialDelay = 60000)
    private void simulateVitalSigns() {
        List<String> patientIds = Arrays.asList("P001", "P002", "P003", "P004", "P005");

        for (String patientId : patientIds) {
            patientService.getPatientByPatientId(patientId).ifPresent(patient -> {
                VitalSigns vitalSigns = generateRealisticVitalSigns(patient);
                kafkaProducer.publishVitalSigns(vitalSigns);
            });
        }
    }

    private VitalSigns generateRealisticVitalSigns(Patient patient) {
        // Generate realistic vital signs with some variation
        int baseHeartRate = 70;
        int baseSystolic = 120;
        int baseDiastolic = 80;
        double baseTemp = 36.8;
        int baseOxygenSat = 98;
        int baseRespRate = 16;

        // Add age-based adjustments
        int ageAdjustment = (patient.getAge() - 40) / 10;
        baseHeartRate += ageAdjustment * 2;
        baseSystolic += ageAdjustment * 5;

        // Add random variation (±10% for most vitals)
        int heartRate = baseHeartRate + random.nextInt(21) - 10; // ±10
        int systolic = baseSystolic + random.nextInt(31) - 15; // ±15
        int diastolic = baseDiastolic + random.nextInt(21) - 10; // ±10
        double temperature = baseTemp + (random.nextDouble() * 2 - 1); // ±1°C
        int oxygenSat = baseOxygenSat + random.nextInt(5) - 2; // ±2%
        int respRate = baseRespRate + random.nextInt(9) - 4; // ±4

        // Occasionally generate abnormal values for testing
        if (random.nextDouble() < 0.15) { // 15% chance of abnormal reading
            switch (random.nextInt(6)) {
                case 0: // High heart rate
                    heartRate = 110 + random.nextInt(40);
                    break;
                case 1: // Low heart rate
                    heartRate = 45 + random.nextInt(10);
                    break;
                case 2: // High blood pressure
                    systolic = 150 + random.nextInt(30);
                    diastolic = 95 + random.nextInt(20);
                    break;
                case 3: // High temperature
                    temperature = 38.5 + random.nextDouble() * 1.5;
                    break;
                case 4: // Low oxygen saturation
                    oxygenSat = 88 + random.nextInt(5);
                    break;
                case 5: // High respiratory rate
                    respRate = 25 + random.nextInt(10);
                    break;
            }
        }

        // Ensure realistic bounds
        heartRate = Math.max(30, Math.min(200, heartRate));
        systolic = Math.max(70, Math.min(200, systolic));
        diastolic = Math.max(40, Math.min(120, diastolic));
        temperature = Math.max(34.0, Math.min(42.0, temperature));
        oxygenSat = Math.max(70, Math.min(100, oxygenSat));
        respRate = Math.max(8, Math.min(40, respRate));

        return new VitalSigns(patient, heartRate, systolic, diastolic,
                Math.round(temperature * 10.0) / 10.0, oxygenSat, respRate);
    }
}
