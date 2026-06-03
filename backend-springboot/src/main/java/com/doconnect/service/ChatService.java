package com.doconnect.service;


import com.doconnect.dto.AppDtos;
import com.doconnect.entity.ChatMessage;
import com.doconnect.entity.ChatRoom;
import com.doconnect.repository.ChatMessageRepository;
import com.doconnect.repository.ChatRoomRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ChatService {
    private final ChatRoomRepository rooms;
    private final ChatMessageRepository messages;
    private final CurrentUserService current;
    private final ModerationService moderation;

    public ChatService(ChatRoomRepository rooms, ChatMessageRepository messages, CurrentUserService current, ModerationService moderation) {
        this.rooms = rooms;
        this.messages = messages;
        this.current = current;
        this.moderation = moderation;
    }

    public List<ChatRoom> rooms() {
        return rooms.findAll();
    }

    public ChatRoom createRoom(AppDtos.ChatRoomRequest request) {
        ChatRoom room = new ChatRoom();
        room.setName(request.name());
        room.setTopic(request.topic());
        return rooms.save(room);
    }

    public ChatMessage send(AppDtos.ChatMessageRequest request) {
        ChatMessage message = new ChatMessage();
        message.setRoom(rooms.findById(request.roomId()).orElseThrow());
        message.setBody(request.body());
        message.setSender(current.user());
        messages.save(message);
        moderation.scan("CHAT", message.getId(), request.body());
        return message;
    }

    public List<ChatMessage> messages(Long roomId) {
        return messages.findByRoomIdOrderByCreatedAtAsc(roomId);
    }
}

