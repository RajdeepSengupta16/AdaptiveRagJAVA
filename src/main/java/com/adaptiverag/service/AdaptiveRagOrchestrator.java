package com.adaptiverag.service;

import com.adaptiverag.model.Grade;
import com.adaptiverag.model.RouteIdentifier;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.web.search.WebSearchEngine;
import dev.langchain4j.web.search.WebSearchInformationResult;
import dev.langchain4j.web.search.WebSearchResults;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdaptiveRagOrchestrator {

    private final ChatLanguageModel chatLanguageModel;
    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;
    private final WebSearchEngine webSearchEngine;
    
    // AI Services for structured output
    private final Router router;
    private final Grader grader;

    interface Router {
        @dev.langchain4j.service.SystemMessage("You are an expert at routing a user question to a vectorstore, web search, or general knowledge base. Use 'vectorstore' for questions related to documents, 'web_search' for recent events, and 'general' for common knowledge.")
        @dev.langchain4j.service.UserMessage("Context: {{context}}\n\nQuestion: {{question}}")
        RouteIdentifier classifyRoute(@V("question") String question, @V("context") String context);
    }

    interface Grader {
        @dev.langchain4j.service.SystemMessage("You are a grader assessing relevance of a retrieved document to a user question. Return 'yes' or 'no' in binaryScore.")
        @dev.langchain4j.service.UserMessage("Retrieved document: \n\n {{context}} \n\n User question: {{question}}")
        Grade gradeDocument(@V("question") String question, @V("context") String context);
    }

    public AdaptiveRagOrchestrator(ChatLanguageModel chatLanguageModel, EmbeddingStore<TextSegment> embeddingStore, EmbeddingModel embeddingModel, WebSearchEngine webSearchEngine) {
        this.chatLanguageModel = chatLanguageModel;
        this.embeddingStore = embeddingStore;
        this.embeddingModel = embeddingModel;
        this.webSearchEngine = webSearchEngine;
        this.router = AiServices.create(Router.class, chatLanguageModel);
        this.grader = AiServices.create(Grader.class, chatLanguageModel);
    }

    public String invokePipeline(String latestQuery, List<ChatMessage> chatHistory) {
        String currentQuery = latestQuery;
        
        // 1. Retrieve initial context
        String context = retrieveContext(currentQuery);
        
        // 2. Classify Query
        RouteIdentifier route = router.classifyRoute(currentQuery, context);
        String routeName = route.getRoute() != null ? route.getRoute().toLowerCase() : "general";
        
        System.out.println("Routed to: " + routeName);

        if (routeName.contains("web_search")) {
            return generateFromWebSearch(currentQuery);
        } else if (routeName.contains("vectorstore") || routeName.contains("index")) {
            // 3. Grade Document
            Grade grade = grader.gradeDocument(currentQuery, context);
            if ("yes".equalsIgnoreCase(grade.getBinaryScore())) {
                return generateAnswer(currentQuery, context);
            } else {
                // 4. Rewrite Query
                System.out.println("Document irrelevant. Rewriting query...");
                String rewrittenQuery = rewriteQuery(currentQuery);
                String newContext = retrieveContext(rewrittenQuery);
                return generateAnswer(rewrittenQuery, newContext);
            }
        } else {
            // General LLM
            return generalLlm(chatHistory);
        }
    }

    private String retrieveContext(String query) {
        dev.langchain4j.data.embedding.Embedding queryEmbedding = embeddingModel.embed(query).content();
        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
                .queryEmbedding(queryEmbedding)
                .maxResults(4)
                .minScore(0.5)
                .build();
        List<EmbeddingMatch<TextSegment>> matches = embeddingStore.search(request).matches();
        return matches.stream()
                .map(match -> match.embedded().text())
                .collect(Collectors.joining("\n\n"));
    }

    private String generateAnswer(String query, String context) {
        String prompt = "You are an assistant for question-answering tasks. Use the following pieces of retrieved context to answer the question. If you don't know the answer, just say that you don't know. Use three sentences maximum and keep the answer concise.\n\nQuestion: " + query + "\n\nContext: " + context + "\n\nAnswer:";
        return chatLanguageModel.generate(prompt);
    }

    private String rewriteQuery(String query) {
        String prompt = "You are a question re-writer that converts an input question to a better version that is optimized for vectorstore retrieval. Look at the input and try to reason about the underlying semantic intent / meaning.\n\nHere is the initial question: \n" + query + "\n\nFormulate an improved question.";
        return chatLanguageModel.generate(prompt);
    }

    private String generateFromWebSearch(String query) {
        if (webSearchEngine == null) {
            return "Web search is disabled. Cannot answer the query.";
        }
        WebSearchResults results = webSearchEngine.search(query);
        String context = results.results().stream()
                .map(WebSearchInformationResult::content)
                .collect(Collectors.joining("\n\n"));
        return generateAnswer(query, context);
    }

    private String generalLlm(List<ChatMessage> chatHistory) {
        return chatLanguageModel.generate(chatHistory).content().text();
    }
}
