package com.devbridge.devassist.dto;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

public class IndexStatusResponse {

    private int indexedFiles;
    private int indexedChunks;
    private LocalDateTime indexedAt;
    private Map<String, Integer> filesByApp = new LinkedHashMap<>();

    public int getIndexedFiles() {
        return indexedFiles;
    }

    public void setIndexedFiles(int indexedFiles) {
        this.indexedFiles = indexedFiles;
    }

    public int getIndexedChunks() {
        return indexedChunks;
    }

    public void setIndexedChunks(int indexedChunks) {
        this.indexedChunks = indexedChunks;
    }

    public LocalDateTime getIndexedAt() {
        return indexedAt;
    }

    public void setIndexedAt(LocalDateTime indexedAt) {
        this.indexedAt = indexedAt;
    }

    public Map<String, Integer> getFilesByApp() {
        return filesByApp;
    }

    public void setFilesByApp(Map<String, Integer> filesByApp) {
        this.filesByApp = filesByApp;
    }
}
