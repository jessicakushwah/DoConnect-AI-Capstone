package com.doconnect.dto;


import java.util.List;

public class AppDtos {
    public record QuestionRequest(String title, String body, List<String> tags) {}
    public record AnswerRequest(String body) {}
    public record BlogRequest(String title, String summary, String content, String category, String imageUrl) {}
    public record CommentRequest(String body) {}
    public record ChatRoomRequest(String name, String topic) {}
    public record ChatMessageRequest(Long roomId, String body) {}
    public record AiTextRequest(String text) {}
}

