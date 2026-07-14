package com.devbridge.devassist.service;

import com.devbridge.devassist.dto.IndexStatusResponse;
import com.devbridge.devassist.model.CodeChunk;
import com.devbridge.devassist.model.SearchResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class CodeIndexService {

    private final List<CodeChunk> chunks = new ArrayList<>();
    private final Map<String, Integer> filesByApp = new LinkedHashMap<>();
    private final Set<String> extensions;
    private final List<String> roots;
    private LocalDateTime indexedAt;
    private int indexedFiles;

    public CodeIndexService(@Value("${devassist.index.roots}") String roots,
                            @Value("${devassist.index.extensions}") String extensions) {
        this.roots = Arrays.asList(roots.split(","));
        this.extensions = new HashSet<>(Arrays.asList(extensions.split(",")));
    }

    @PostConstruct
    public void init() {
        rebuildIndex();
    }

    public synchronized IndexStatusResponse rebuildIndex() {
        chunks.clear();
        filesByApp.clear();
        indexedFiles = 0;

        for (String root : roots) {
            Path rootPath = Paths.get(root.trim()).toAbsolutePath().normalize();
            if (Files.exists(rootPath)) {
                indexRoot(rootPath);
            }
        }

        indexedAt = LocalDateTime.now();
        return status();
    }

    public synchronized IndexStatusResponse status() {
        IndexStatusResponse response = new IndexStatusResponse();
        response.setIndexedFiles(indexedFiles);
        response.setIndexedChunks(chunks.size());
        response.setIndexedAt(indexedAt);
        response.setFilesByApp(new LinkedHashMap<>(filesByApp));
        return response;
    }

    public synchronized List<SearchResult> search(String question, int limit) {
        List<String> terms = tokenize(question);
        if (terms.isEmpty()) {
            return Collections.emptyList();
        }

        List<SearchResult> results = new ArrayList<>();
        for (CodeChunk chunk : chunks) {
            int score = score(chunk, terms);
            if (score > 0) {
                results.add(new SearchResult(chunk, score));
            }
        }

        results.sort(Comparator.comparing(SearchResult::getScore).reversed());
        if (results.size() <= limit) {
            return results;
        }
        return new ArrayList<>(results.subList(0, limit));
    }

    private void indexRoot(Path rootPath) {
        String appName = appName(rootPath);
        try (Stream<Path> stream = Files.walk(rootPath)) {
            List<Path> files = stream
                    .filter(Files::isRegularFile)
                    .filter(this::isSupported)
                    .filter(path -> !path.toString().contains("\\target\\"))
                    .filter(path -> !path.toString().contains("\\node_modules\\"))
                    .collect(Collectors.toList());

            for (Path file : files) {
                indexFile(appName, rootPath, file);
            }
        } catch (IOException ignored) {
            // Demo-safe indexing: unreadable roots are skipped and status still reports what was indexed.
        }
    }

    private void indexFile(String appName, Path rootPath, Path file) {
        try {
            String content = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
            if (content.trim().isEmpty()) {
                return;
            }

            indexedFiles++;
            filesByApp.put(appName, filesByApp.getOrDefault(appName, 0) + 1);
            String relativePath = rootPath.relativize(file).toString();
            for (String part : splitContent(content)) {
                chunks.add(new CodeChunk(appName, file.getFileName().toString(), relativePath, part));
            }
        } catch (IOException ignored) {
            // Skip unreadable files for local MVP.
        }
    }

    private List<String> splitContent(String content) {
        List<String> lines = Arrays.asList(content.split("\\R"));
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (int i = 0; i < lines.size(); i++) {
            current.append(lines.get(i)).append('\n');
            if ((i + 1) % 45 == 0) {
                parts.add(current.toString().trim());
                current.setLength(0);
            }
        }

        if (current.length() > 0) {
            parts.add(current.toString().trim());
        }
        return parts;
    }

    private boolean isSupported(Path path) {
        String fileName = path.getFileName().toString().toLowerCase();
        for (String extension : extensions) {
            if (fileName.endsWith(extension.trim().toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private String appName(Path rootPath) {
        String name = rootPath.getFileName().toString().toLowerCase();
        if (name.contains("tenant")) {
            return "TenantTrack Portal";
        }
        if (name.contains("logicore")) {
            return "LogiCore OMS";
        }
        return rootPath.getFileName().toString();
    }

    private int score(CodeChunk chunk, List<String> terms) {
        String haystack = (chunk.getFileName() + " " + chunk.getPath() + " " + chunk.getContent()).toLowerCase();
        int score = 0;
        for (String term : terms) {
            if (haystack.contains(term)) {
                score += 2;
            }
            if (chunk.getFileName().toLowerCase().contains(term)) {
                score += 4;
            }
            if (chunk.getPath().toLowerCase().contains(term)) {
                score += 3;
            }
        }
        return score;
    }

    private List<String> tokenize(String text) {
        Set<String> stopWords = new HashSet<>(Arrays.asList(
                "the", "is", "a", "an", "to", "for", "of", "and", "or", "in", "on", "how", "does", "which",
                "where", "what", "use", "uses", "used", "with", "from", "by", "api"
        ));
        return Arrays.stream(text.toLowerCase().split("[^a-z0-9]+"))
                .filter(token -> token.length() > 2)
                .filter(token -> !stopWords.contains(token))
                .distinct()
                .collect(Collectors.toList());
    }
}
