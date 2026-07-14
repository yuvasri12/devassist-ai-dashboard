package com.devbridge.devassist.dto;

import java.util.ArrayList;
import java.util.List;

public class AskResponse {

    private String question;
    private String answer;
    private List<SourceReference> references = new ArrayList<>();
    private List<RetrievedChunk> retrievedChunks = new ArrayList<>();

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public List<SourceReference> getReferences() {
        return references;
    }

    public void setReferences(List<SourceReference> references) {
        this.references = references;
    }

    public List<RetrievedChunk> getRetrievedChunks() {
        return retrievedChunks;
    }

    public void setRetrievedChunks(List<RetrievedChunk> retrievedChunks) {
        this.retrievedChunks = retrievedChunks;
    }
}
