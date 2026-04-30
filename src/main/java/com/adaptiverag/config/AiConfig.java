package com.adaptiverag.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.model.openai.OpenAiModelName;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.qdrant.QdrantEmbeddingStore;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.web.search.tavily.TavilyWebSearchEngine;
import dev.langchain4j.web.search.WebSearchEngine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Value("${app.openai.api-key}")
    private String openAiApiKey;

    @Value("${app.tavily.api-key}")
    private String tavilyApiKey;

    @Value("${app.qdrant.url}")
    private String qdrantUrl;

    @Value("${app.qdrant.api-key}")
    private String qdrantApiKey;

    @Value("${app.qdrant.docs-collection}")
    private String docsCollectionName;

    @Bean
    public ChatLanguageModel chatLanguageModel() {
        if (openAiApiKey == null || openAiApiKey.isBlank()) {
            return null; // Handle disabled state or mock for tests
        }
        return OpenAiChatModel.builder()
                .apiKey(openAiApiKey)
                .modelName(OpenAiModelName.GPT_4_O)
                .temperature(0.0)
                .build();
    }

    @Bean
    public EmbeddingModel embeddingModel() {
        if (openAiApiKey == null || openAiApiKey.isBlank()) {
            return null;
        }
        return OpenAiEmbeddingModel.builder()
                .apiKey(openAiApiKey)
                .modelName(OpenAiModelName.TEXT_EMBEDDING_3_SMALL)
                .build();
    }

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        return QdrantEmbeddingStore.builder()
                .host(qdrantUrl.replace("http://", "").replace("https://", "").split(":")[0])
                .port(Integer.parseInt(qdrantUrl.substring(qdrantUrl.lastIndexOf(":") + 1)))
                .collectionName(docsCollectionName)
                .apiKey(qdrantApiKey == null || qdrantApiKey.isEmpty() ? null : qdrantApiKey)
                .useTls(qdrantUrl.startsWith("https"))
                .build();
    }

    @Bean
    public WebSearchEngine webSearchEngine() {
        if (tavilyApiKey == null || tavilyApiKey.isBlank()) {
            return null;
        }
        return TavilyWebSearchEngine.builder()
                .apiKey(tavilyApiKey)
                .build();
    }
}
