package com.aicontext.app.semantic;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.model.chat.ChatLanguageModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MemoryExtractionService {

    private final ChatLanguageModel chatLanguageModel;
    private final ObjectMapper objectMapper;

    private static final String PROMPT_TEMPLATE = """
            Analyze this AI conversation and extract structured memories. Return ONLY a JSON array.
            Each object must have:
            - "type": one of ARCHITECTURE_DECISION, BUG, CONSTRAINT, TODO, CODE_DISCUSSION, CONTEXT
            - "title": short title (max 100 chars)
            - "content": full detail
            - "importance": integer 1-10
            - "resolved": boolean

            Extract only genuinely important items. Return [] if nothing notable.

            Conversation:
            %s

            JSON array:""";

    public List<ExtractedMemory> extract(String text) {
        if (chatLanguageModel == null) return Collections.emptyList();
        try {
            String prompt = PROMPT_TEMPLATE.formatted(text.length() > 6000 ? text.substring(0, 6000) : text);
            String response = chatLanguageModel.generate(prompt);
            if (response == null || response.isBlank()) return Collections.emptyList();
            int start = response.indexOf('['), end = response.lastIndexOf(']');
            if (start == -1 || end <= start) return Collections.emptyList();
            return objectMapper.readValue(response.substring(start, end + 1), new TypeReference<>() {});
        } catch (Exception e) {
            log.warn("Memory extraction failed: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    public record ExtractedMemory(String type, String title, String content, int importance, boolean resolved) {}
}
