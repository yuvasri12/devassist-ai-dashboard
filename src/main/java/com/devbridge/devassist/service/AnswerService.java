package com.devbridge.devassist.service;

import com.devbridge.devassist.dto.AskResponse;
import com.devbridge.devassist.dto.RetrievedChunk;
import com.devbridge.devassist.dto.SourceReference;
import com.devbridge.devassist.model.CodeChunk;
import com.devbridge.devassist.model.SearchResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class AnswerService {

    private final CodeIndexService codeIndexService;
    private final GeminiClient geminiClient;

    public AnswerService(CodeIndexService codeIndexService, GeminiClient geminiClient) {
        this.codeIndexService = codeIndexService;
        this.geminiClient = geminiClient;
    }

    public AskResponse answer(String question) {
        List<SearchResult> results = codeIndexService.search(question, 5);

        AskResponse response = new AskResponse();
        response.setQuestion(question);

        if (results.isEmpty()) {
            response.setAnswer("Not found in indexed files. Rebuild the index or add the missing source files.");
            return response;
        }

        response.setRetrievedChunks(toRetrievedChunks(results));
        response.setReferences(toReferences(results));
        response.setAnswer(geminiClient.answerWithGemini(question, results)
                .orElse(buildAnswer(question, results)));
        return response;
    }

    private String buildAnswer(String question, List<SearchResult> results) {
        String lower = question.toLowerCase();
        StringBuilder answer = new StringBuilder();

        if (lower.contains("tracking") || lower.contains("track")) {
            answer.append("TenantTrack gets shipment tracking details by calling the tracking API exposed by LogiCore OMS. ");
            answer.append("The most relevant source files show the frontend tracking service/request model and the backend tracking controller/service flow. ");
        } else if (lower.contains("status")) {
            answer.append("Shipment status is handled in the LogiCore OMS backend. ");
            answer.append("The retrieved service/controller files show where status is updated and where history is exposed for tracking. ");
        } else if (lower.contains("warehouse") || lower.contains("dispatch")) {
            answer.append("Warehouse and dispatch actions belong to LogiCore OMS. ");
            answer.append("Those actions update shipment state, and TenantTrack later displays the public tracking result. ");
        } else {
            answer.append("DevAssist AI found relevant source files in the indexed applications. ");
            answer.append("Use the references below to verify the exact implementation. ");
        }

        answer.append("Top references: ");
        Set<String> names = new LinkedHashSet<>();
        for (SearchResult result : results) {
            CodeChunk chunk = result.getChunk();
            names.add(chunk.getAppName() + " / " + chunk.getPath());
        }
        answer.append(String.join("; ", names));
        answer.append(".");
        return answer.toString();
    }

    private List<RetrievedChunk> toRetrievedChunks(List<SearchResult> results) {
        List<RetrievedChunk> chunks = new ArrayList<>();
        for (SearchResult result : results) {
            CodeChunk chunk = result.getChunk();
            chunks.add(new RetrievedChunk(
                    chunk.getAppName(),
                    chunk.getFileName(),
                    chunk.getPath(),
                    snippet(chunk.getContent()),
                    result.getScore()
            ));
        }
        return chunks;
    }

    private List<SourceReference> toReferences(List<SearchResult> results) {
        List<SourceReference> references = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (SearchResult result : results) {
            CodeChunk chunk = result.getChunk();
            String key = chunk.getAppName() + "|" + chunk.getPath();
            if (seen.add(key)) {
                references.add(new SourceReference(
                        chunk.getAppName(),
                        chunk.getFileName(),
                        chunk.getPath(),
                        result.getScore()
                ));
            }
        }
        return references;
    }

    private String snippet(String content) {
        String compact = content.replace("\r", "").trim();
        if (compact.length() <= 900) {
            return compact;
        }
        return compact.substring(0, 900) + "\n...";
    }
}
