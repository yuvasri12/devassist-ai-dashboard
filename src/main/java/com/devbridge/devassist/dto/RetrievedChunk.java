package com.devbridge.devassist.dto;

public class RetrievedChunk {

    private String appName;
    private String fileName;
    private String path;
    private String snippet;
    private int score;

    public RetrievedChunk() {
    }

    public RetrievedChunk(String appName, String fileName, String path, String snippet, int score) {
        this.appName = appName;
        this.fileName = fileName;
        this.path = path;
        this.snippet = snippet;
        this.score = score;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getSnippet() {
        return snippet;
    }

    public void setSnippet(String snippet) {
        this.snippet = snippet;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}
