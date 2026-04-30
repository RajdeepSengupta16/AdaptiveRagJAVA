package com.adaptiverag.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "chat_histories")
public class ChatSessionRecord {
    @Id
    private String sessionId;
    
    private List<ChatMessage> messages;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatMessage {
        private String type; // 'human', 'ai'
        private String content;
    }
}
