package com.adaptiverag.service;

import com.adaptiverag.model.ChatSessionRecord;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;

@Service
public class ChatMemoryService {

    private final ChatMemoryRepository repository;

    public ChatMemoryService(ChatMemoryRepository repository) {
        this.repository = repository;
    }

    public List<ChatMessage> getSessionMessages(String sessionId) {
        ChatSessionRecord record = repository.findById(sessionId).orElse(null);
        if (record == null || record.getMessages() == null) {
            return new ArrayList<>();
        }
        return record.getMessages().stream().map(msg -> {
            if ("ai".equals(msg.getType())) {
                return dev.langchain4j.data.message.AiMessage.aiMessage(msg.getContent());
            } else {
                return dev.langchain4j.data.message.UserMessage.userMessage(msg.getContent());
            }
        }).collect(Collectors.toList());
    }

    public void addMessage(String sessionId, String type, String content) {
        ChatSessionRecord record = repository.findById(sessionId).orElse(new ChatSessionRecord(sessionId, new ArrayList<>()));
        if (record.getMessages() == null) {
            record.setMessages(new ArrayList<>());
        }
        record.getMessages().add(new ChatSessionRecord.ChatMessage(type, content));
        repository.save(record);
    }
}
