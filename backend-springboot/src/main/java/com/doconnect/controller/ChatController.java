package com.doconnect.controller;


import com.doconnect.dto.AppDtos;
import com.doconnect.entity.ChatMessage;
import com.doconnect.entity.ChatRoom;
import com.doconnect.service.ChatService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatService chat;

    public ChatController(ChatService chat) {
        this.chat = chat;
    }

    @GetMapping("/rooms")
    public List<ChatRoom> rooms() {
        return chat.rooms();
    }

    @PostMapping("/rooms")
    public ChatRoom createRoom(@RequestBody AppDtos.ChatRoomRequest request) {
        return chat.createRoom(request);
    }

    @GetMapping("/rooms/{id}/messages")
    public List<ChatMessage> messages(@PathVariable Long id) {
        return chat.messages(id);
    }

    @PostMapping("/messages")
    public ChatMessage send(@RequestBody AppDtos.ChatMessageRequest request) {
        return chat.send(request);
    }

    @MessageMapping("/chat")
    @SendTo("/topic/messages")
    public AppDtos.ChatMessageRequest socket(AppDtos.ChatMessageRequest message) {
        return message;
    }
}

