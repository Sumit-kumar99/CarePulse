package com.healthcare.HealthCare.dto;

import java.time.LocalDateTime;

public class VitalSignsDTO {

    private String patientId; // Only the ID, no full Patient object
    private Integer heartRate;
    private Integer systolicBP;
    private Integer diastolicBP;
    private Double temperature;
    private Integer oxygenSaturation;
    private Integer respiratoryRate;
    private LocalDateTime timestamp;

    // Constructors
    public VitalSignsDTO() {}

    public VitalSignsDTO(String patientId, Integer heartRate, Integer systolicBP,
                         Integer diastolicBP, Double temperature,
                         Integer oxygenSaturation, Integer respiratoryRate,
                         LocalDateTime timestamp) {
        this.patientId = patientId;
        this.heartRate = heartRate;
        this.systolicBP = systolicBP;
        this.diastolicBP = diastolicBP;
        this.temperature = temperature;
        this.oxygenSaturation = oxygenSaturation;
        this.respiratoryRate = respiratoryRate;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public Integer getHeartRate() { return heartRate; }
    public void setHeartRate(Integer heartRate) { this.heartRate = heartRate; }

    public Integer getSystolicBP() { return systolicBP; }
    public void setSystolicBP(Integer systolicBP) { this.systolicBP = systolicBP; }

    public Integer getDiastolicBP() { return diastolicBP; }
    public void setDiastolicBP(Integer diastolicBP) { this.diastolicBP = diastolicBP; }

    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }

    public Integer getOxygenSaturation() { return oxygenSaturation; }
    public void setOxygenSaturation(Integer oxygenSaturation) { this.oxygenSaturation = oxygenSaturation; }

    public Integer getRespiratoryRate() { return respiratoryRate; }
    public void setRespiratoryRate(Integer respiratoryRate) { this.respiratoryRate = respiratoryRate; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}