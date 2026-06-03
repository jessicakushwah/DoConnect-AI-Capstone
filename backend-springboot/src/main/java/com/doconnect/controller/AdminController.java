package com.doconnect.controller;


import com.doconnect.entity.AlertStatus;
import com.doconnect.entity.ModerationAlert;
import com.doconnect.service.AnalyticsService;
import com.doconnect.service.ModerationService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AdminController {
    private final AnalyticsService analytics;
    private final ModerationService moderation;

    public AdminController(AnalyticsService analytics, ModerationService moderation) {
        this.analytics = analytics;
        this.moderation = moderation;
    }

    @GetMapping("/admin/analytics")
    public Map<String, Object> analytics() {
        return analytics.dashboard();
    }

    @GetMapping("/moderation/alerts")
    public List<ModerationAlert> alerts() {
        return moderation.all();
    }

    @PutMapping("/moderation/alerts/{id}")
    public ModerationAlert update(@PathVariable Long id, @RequestParam AlertStatus status) {
        return moderation.update(id, status);
    }
}

