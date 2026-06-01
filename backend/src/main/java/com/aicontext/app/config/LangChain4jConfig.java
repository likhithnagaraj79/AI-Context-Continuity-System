package com.aicontext.app.config;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.model.output.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.stream.Collectors;

@Configuration
@Slf4j
public class LangChain4jConfig {

    @Value("${openai.api-key:}") private String openAiApiKey;
    @Value("${openai.embedding-model:text-embedding-3-small}") private String embeddingModel;
    @Value("${openai.chat-model:gpt-4o-mini}") private String chatModel;

    @Bean
    public EmbeddingModel embeddingModel() {
        if (openAiApiKey.isBlank()) {
            log.warn("OPENAI_API_KEY not set — using no-op embedding model");
            return new EmbeddingModel() {
                @Override
                public Response<List<Embedding>> embedAll(List<TextSegment> textSegments) {
                    List<Embedding> zeros = textSegments.stream()
                            .map(t -> Embedding.from(new float[1536]))
                            .collect(Collectors.toList());
                    return Response.from(zeros);
                }
            };
        }
        return OpenAiEmbeddingModel.builder().apiKey(openAiApiKey).modelName(embeddingModel).build();
    }

    @Bean
    public ChatLanguageModel chatLanguageModel() {
        if (openAiApiKey.isBlank()) {
            log.warn("OPENAI_API_KEY not set — LLM memory extraction disabled");
            return messages -> null;
        }
        return OpenAiChatModel.builder().apiKey(openAiApiKey).modelName(chatModel).temperature(0.2).build();
    }
}
