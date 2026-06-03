package com.doconnect.service;

import com.doconnect.entity.Question;
import com.doconnect.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AiService {
    private final QuestionRepository questions;

    public AiService(QuestionRepository questions) {
        this.questions = questions;
    }

    public List<String> predictTags(String text) {
        String value = text == null ? "" : text.toLowerCase();
        Map<String, List<String>> rules = new LinkedHashMap<>();
        rules.put("react", List.of("react", "jsx", "router", "state", "hook"));
        rules.put("spring-boot", List.of("spring", "boot", "api", "controller", "jpa"));
        rules.put("mysql", List.of("mysql", "database", "sql", "query", "table"));
        rules.put("java", List.of("java", "exception", "class", "object"));
        rules.put("javascript", List.of("javascript", "promise", "array", "node"));
        rules.put("security", List.of("jwt", "auth", "login", "token", "password"));
        rules.put("ai", List.of("ai", "recommendation", "nlp", "chatbot", "sentiment"));
        return rules.entrySet().stream().filter(e -> e.getValue().stream().anyMatch(value::contains))
                .map(Map.Entry::getKey).limit(5).collect(Collectors.toList());
    }

    public String answer(String title, String body) {
        List<String> tags = predictTags(title + " " + body);
        String topic = tags.isEmpty() ? "the problem" : String.join(", ", tags);
        return "First check the exact error message and reproduce it with a small example. For " + topic
                + ", verify configuration, input data, and the expected output. Then isolate the failing layer, test one change at a time, and add validation so the same issue is easier to catch next time.";
    }

    public String summarize(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String clean = text.replaceAll("\\s+", " ").trim();
        return clean.length() <= 180 ? clean : clean.substring(0, 180) + "...";
    }

    public String improveGrammar(String text) {
        if (text == null) {
            return "";
        }
        String clean = text.trim().replaceAll("\\s+", " ");
        if (clean.isBlank()) {
            return clean;
        }
        return clean.substring(0, 1).toUpperCase() + clean.substring(1);
    }

    public String sentiment(String text) {
        String value = text == null ? "" : text.toLowerCase();
        long positive = List.of("good", "great", "thanks", "solved", "helpful", "best").stream().filter(value::contains)
                .count();
        long negative = List.of("bad", "hate", "angry", "worst", "broken", "stupid").stream().filter(value::contains)
                .count();
        if (positive > negative) {
            return "POSITIVE";
        }
        if (negative > positive) {
            return "NEGATIVE";
        }
        return "NEUTRAL";
    }

    public int toxicity(String text) {
        String value = text == null ? "" : text.toLowerCase();
        int score = 0;
        for (String word : List.of("spam", "idiot", "stupid", "hate", "nonsense", "scam")) {
            if (value.contains(word)) {
                score += 25;
            }
        }
        return Math.min(score, 100);
    }

    public List<Question> similar(String text) {
        List<String> tags = predictTags(text);
        String query = tags.isEmpty() ? text : tags.get(0);
        return questions.findByTitleContainingIgnoreCaseOrBodyContainingIgnoreCaseOrderByCreatedAtDesc(query, query)
                .stream().limit(6).toList();
    }
}
