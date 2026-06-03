package com.doconnect.service;


import com.doconnect.entity.AlertStatus;
import com.doconnect.entity.ModerationAlert;
import com.doconnect.repository.ModerationAlertRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ModerationService {
    private final ModerationAlertRepository alerts;
    private final AiService ai;

    public ModerationService(ModerationAlertRepository alerts, AiService ai) {
        this.alerts = alerts;
        this.ai = ai;
    }

    public void scan(String type, Long id, String body) {
        int score = ai.toxicity(body);
        if (score >= 50) {
            ModerationAlert alert = new ModerationAlert();
            alert.setContentType(type);
            alert.setContentId(id);
            alert.setReason("Possible toxic or spam content");
            alert.setToxicityScore(score);
            alerts.save(alert);
        }
    }

    public List<ModerationAlert> all() {
        return alerts.findAllByOrderByCreatedAtDesc();
    }

    public ModerationAlert update(Long id, AlertStatus status) {
        ModerationAlert alert = alerts.findById(id).orElseThrow();
        alert.setStatus(status);
        return alerts.save(alert);
    }
}

