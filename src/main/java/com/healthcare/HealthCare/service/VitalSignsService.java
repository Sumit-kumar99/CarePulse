package com.healthcare.HealthCare.service;


import com.healthcare.HealthCare.model.VitalSigns;
import com.healthcare.HealthCare.repository.VitalSignsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class VitalSignsService {

    @Autowired
    private VitalSignsRepository vitalSignsRepository;

    @Autowired
    private WebSocketService webSocketService;

    public VitalSigns saveVitalSigns(VitalSigns vitalSigns) {
        VitalSigns saved = vitalSignsRepository.save(vitalSigns);
        webSocketService.sendVitalSignsUpdate(saved);
        return saved;
    }

    public List<VitalSigns> getVitalSignsByPatientId(String patientId) {
        return vitalSignsRepository.findByPatientIdOrderByTimestampDesc(patientId);
    }

    public List<VitalSigns> getRecentVitalSigns(String patientId, LocalDateTime since) {
        return vitalSignsRepository.findByPatientIdAndTimestampAfter(patientId, since);
    }

    public VitalSigns getLatestVitalSigns(Long patientId) {
        return vitalSignsRepository.findLatestByPatientId(patientId);
    }
}