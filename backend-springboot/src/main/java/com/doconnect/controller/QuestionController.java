package com.doconnect.controller;


import com.doconnect.dto.AppDtos;
import com.doconnect.entity.Answer;
import com.doconnect.entity.Question;
import com.doconnect.entity.Tag;
import com.doconnect.service.AiService;
import com.doconnect.service.QuestionService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class QuestionController {
    private final QuestionService service;
    private final AiService ai;

    public QuestionController(QuestionService service, AiService ai) {
        this.service = service;
        this.ai = ai;
    }

    @GetMapping("/questions")
    public List<Question> questions(@RequestParam(required = false) String search) {
        return service.all(search);
    }

    @GetMapping("/questions/{id}")
    public Question question(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping("/questions")
    public Question create(@RequestBody AppDtos.QuestionRequest request) {
        return service.create(request);
    }

    @GetMapping("/questions/{id}/answers")
    public List<Answer> answers(@PathVariable Long id) {
        return service.answers(id);
    }

    @PostMapping("/questions/{id}/answers")
    public Answer answer(@PathVariable Long id, @RequestBody AppDtos.AnswerRequest request) {
        return service.answer(id, request);
    }

    @GetMapping("/tags/trending")
    public List<Tag> tags() {
        return service.trendingTags();
    }

    @GetMapping("/questions/trending")
    public List<Question> trending() {
        return service.trending();
    }

    @PostMapping("/ai/tags")
    public Map<String, Object> tags(@RequestBody AppDtos.AiTextRequest request) {
        return Map.of("tags", ai.predictTags(request.text()));
    }

    @PostMapping("/ai/answer")
    public Map<String, Object> answer(@RequestBody AppDtos.QuestionRequest request) {
        return Map.of("answer", ai.answer(request.title(), request.body()), "summary", ai.summarize(request.body()), "tags", ai.predictTags(request.title() + " " + request.body()));
    }

    @PostMapping("/ai/improve")
    public Map<String, String> improve(@RequestBody AppDtos.AiTextRequest request) {
        return Map.of("text", ai.improveGrammar(request.text()));
    }

    @PostMapping("/ai/similar")
    public List<Question> similar(@RequestBody AppDtos.AiTextRequest request) {
        return ai.similar(request.text());
    }
}

