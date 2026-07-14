package com.devbridge.devassist.service;

import com.devbridge.devassist.model.SearchResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class GeminiClient {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String apiKey;
    private final String model;

    public GeminiClient(@Value("${gemini.api.key:}") String apiKey,
                        @Value("${gemini.model:gemini-2.0-flash}") String model) {
        this.apiKey = apiKey;
        this.model = model;
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.trim().isEmpty();
    }

    public Optional<String> answerWithGemini(String question, List<SearchResult> results) {
        if (!isConfigured()) {
            return Optional.empty();
        }

        try {
            String prompt = buildPrompt(question, results);
            String url = "https://generativelanguage.googleapis.com/v1beta/models/" + model
                    + ":generateContent?key=" + apiKey;

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> request = new LinkedHashMap<>();
            List<Object> contents = new ArrayList<>();
            Map<String, Object> content = new LinkedHashMap<>();
            List<Object> parts = new ArrayList<>();
            Map<String, String> textPart = new LinkedHashMap<>();
            textPart.put("text", prompt);
            parts.add(textPart);
            content.put("parts", parts);
            contents.add(content);
            request.put("contents", contents);

            String raw = restTemplate.postForObject(url, new HttpEntity<>(request, headers), String.class);
            JsonNode root = objectMapper.readTree(raw);
            JsonNode text = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
            if (text.isMissingNode() || text.asText().trim().isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(text.asText());
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }

    private String buildPrompt(String question, List<SearchResult> results) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are DevAssist AI, a developer support assistant.\n");
        prompt.append("Answer only using the indexed source context below.\n");
        prompt.append("If the answer is missing, say: not found in indexed files.\n");
        prompt.append("Always mention file references by app and path.\n\n");
        prompt.append("Question: ").append(question).append("\n\n");
        prompt.append("Indexed source context:\n");
        for (SearchResult result : results) {
            prompt.append("\n---\n");
            prompt.append("App: ").append(result.getChunk().getAppName()).append("\n");
            prompt.append("Path: ").append(result.getChunk().getPath()).append("\n");
            prompt.append(result.getChunk().getContent());
            prompt.append("\n");
        }
        return prompt.toString();
    }
}
