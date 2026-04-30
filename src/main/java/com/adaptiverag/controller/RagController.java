package com.adaptiverag.controller;

import com.adaptiverag.model.QueryRequest;
import com.adaptiverag.model.RagResponse;
import com.adaptiverag.service.AdaptiveRagOrchestrator;
import com.adaptiverag.service.ChatMemoryService;
import com.adaptiverag.service.DocumentService;
import dev.langchain4j.data.message.ChatMessage;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/rag")
@CrossOrigin(origins = "*") // Allow Streamlit to call this API
public class RagController {

    private final AdaptiveRagOrchestrator orchestrator;
    private final ChatMemoryService chatMemoryService;
    private final DocumentService documentService;

    public RagController(AdaptiveRagOrchestrator orchestrator, ChatMemoryService chatMemoryService, DocumentService documentService) {
        this.orchestrator = orchestrator;
        this.chatMemoryService = chatMemoryService;
        this.documentService = documentService;
    }

    @PostMapping("/query")
    public ResponseEntity<RagResponse> query(@RequestBody QueryRequest req) {
        String sessionId = req.getSessionId();
        String query = req.getQuery();

        // Save user message
        chatMemoryService.addMessage(sessionId, "human", query);

        // Fetch full history
        List<ChatMessage> chatHistory = chatMemoryService.getSessionMessages(sessionId);

        // Invoke pipeline
        String responseContent = orchestrator.invokePipeline(query, chatHistory);

        // Save AI message
        chatMemoryService.addMessage(sessionId, "ai", responseContent);

        RagResponse response = new RagResponse(new RagResponse.Result("ai", responseContent));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/documents/upload")
    public ResponseEntity<Map<String, Boolean>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestHeader(value = "X-Description", defaultValue = "Uploaded Document") String description) {
        
        boolean status = documentService.processAndUpload(file, description);
        
        Map<String, Boolean> response = new HashMap<>();
        response.put("status", status);
        
        if (status) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
