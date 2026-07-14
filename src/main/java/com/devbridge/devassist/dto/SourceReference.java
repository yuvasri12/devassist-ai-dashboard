package com.devbridge.devassist.dto;

public class SourceReference {

    private String appName;
    private String fileName;
    private String path;
    private int score;

    public SourceReference() {
    }

    public SourceReference(String appName, String fileName, String path, int score) {
        this.appName = appName;
        this.fileName = fileName;
        this.path = path;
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

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}
