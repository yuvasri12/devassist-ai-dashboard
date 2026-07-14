package com.devbridge.devassist.model;

public class CodeChunk {

    private final String appName;
    private final String fileName;
    private final String path;
    private final String content;

    public CodeChunk(String appName, String fileName, String path, String content) {
        this.appName = appName;
        this.fileName = fileName;
        this.path = path;
        this.content = content;
    }

    public String getAppName() {
        return appName;
    }

    public String getFileName() {
        return fileName;
    }

    public String getPath() {
        return path;
    }

    public String getContent() {
        return content;
    }
}
