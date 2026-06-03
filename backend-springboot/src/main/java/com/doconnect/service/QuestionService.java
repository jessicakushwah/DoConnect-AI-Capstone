package com.doconnect.service;


import com.doconnect.dto.AppDtos;
import com.doconnect.exception.ApiException;
import com.doconnect.entity.*;
import com.doconnect.repository.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class QuestionService {
    private final QuestionRepository questions;
    private final AnswerRepository answers;
    private final TagRepository tags;
    private final CurrentUserService current;
    private final AiService ai;
    private final ModerationService moderation;

    public QuestionService(QuestionRepository questions, AnswerRepository answers, TagRepository tags, CurrentUserService current, AiService ai, ModerationService moderation) {
        this.questions = questions;
        this.answers = answers;
        this.tags = tags;
        this.current = current;
        this.ai = ai;
        this.moderation = moderation;
    }

    public List<Question> all(String search) {
        if (search != null && !search.isBlank()) {
            return questions.findByTitleContainingIgnoreCaseOrBodyContainingIgnoreCaseOrderByCreatedAtDesc(search, search);
        }
        return questions.findAllByOrderByCreatedAtDesc();
    }

    public Question get(Long id) {
        Question question = questions.findById(id).orElseThrow(() -> new ApiException("Question not found"));
        question.setViews(question.getViews() + 1);
        return questions.save(question);
    }

    public Question create(AppDtos.QuestionRequest request) {
        Question question = new Question();
        question.setTitle(request.title());
        question.setBody(request.body());
        question.setAuthor(current.user());
        question.setSentiment(ai.sentiment(request.title() + " " + request.body()));
        List<String> names = request.tags() == null || request.tags().isEmpty() ? ai.predictTags(request.title() + " " + request.body()) : request.tags();
        for (String name : names) {
            if (name == null || name.isBlank()) {
                continue;
            }
            Tag tag = tags.findByNameIgnoreCase(name.trim()).orElseGet(() -> {
                Tag created = new Tag();
                created.setName(name.trim().toLowerCase());
                created.setDescription("Questions about " + name.trim().toLowerCase());
                return created;
            });
            tag.setUsageCount(tag.getUsageCount() + 1);
            question.getTags().add(tags.save(tag));
        }
        questions.save(question);
        moderation.scan("QUESTION", question.getId(), request.title() + " " + request.body());
        return question;
    }

    public Answer answer(Long questionId, AppDtos.AnswerRequest request) {
        Question question = questions.findById(questionId).orElseThrow(() -> new ApiException("Question not found"));
        Answer answer = new Answer();
        answer.setQuestion(question);
        answer.setBody(request.body());
        answer.setAuthor(current.user());
        answers.save(answer);
        moderation.scan("ANSWER", answer.getId(), request.body());
        return answer;
    }

    public List<Answer> answers(Long questionId) {
        return answers.findByQuestionIdOrderByAcceptedDescScoreDesc(questionId);
    }

    public List<Tag> trendingTags() {
        return tags.findTop12ByOrderByUsageCountDesc();
    }

    public List<Question> trending() {
        return questions.findTop10ByOrderByScoreDesc();
    }
}

