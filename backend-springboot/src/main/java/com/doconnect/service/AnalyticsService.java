package com.doconnect.service;


import com.doconnect.repository.*;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class AnalyticsService {
    private final UserRepository users;
    private final QuestionRepository questions;
    private final AnswerRepository answers;
    private final BlogPostRepository blogs;
    private final TagRepository tags;
    private final ModerationAlertRepository alerts;

    public AnalyticsService(UserRepository users, QuestionRepository questions, AnswerRepository answers, BlogPostRepository blogs, TagRepository tags, ModerationAlertRepository alerts) {
        this.users = users;
        this.questions = questions;
        this.answers = answers;
        this.blogs = blogs;
        this.tags = tags;
        this.alerts = alerts;
    }

    public Map<String, Object> dashboard() {
        return Map.of(
                "users", users.count(),
                "questions", questions.count(),
                "answers", answers.count(),
                "blogs", blogs.count(),
                "tags", tags.findTop12ByOrderByUsageCountDesc(),
                "moderationAlerts", alerts.count(),
                "engagement", questions.count() + answers.count() + blogs.count()
        );
    }
}

