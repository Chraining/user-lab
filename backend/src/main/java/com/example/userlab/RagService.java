package com.example.userlab;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class RagService {

    private static final int DIM = 512;

    public record Snippet(String id, String content, double score) {}

    private record IndexedChunk(String id, String content, double[] vector) {}

    private final List<IndexedChunk> chunks = new ArrayList<>();

    public RagService(@Value("${app.knowledge.path:knowledge/course.txt}") String knowledgePath) {
        loadKnowledge(resolvePath(knowledgePath));
    }

    private Path resolvePath(String configured) {
        Path direct = Path.of(configured);
        if (Files.exists(direct)) {
            return direct;
        }
        Path nested = Path.of("backend").resolve(configured);
        if (Files.exists(nested)) {
            return nested;
        }
        return direct;
    }

    private void loadKnowledge(Path file) {
        if (!Files.exists(file)) {
            return;
        }
        try {
            String raw = Files.readString(file, StandardCharsets.UTF_8);
            String[] parts = raw.split("\\R---\\R");
            int idx = 1;
            for (String part : parts) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    String id = "S" + idx++;
                    chunks.add(new IndexedChunk(id, trimmed, embed(trimmed)));
                }
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load knowledge base: " + file, ex);
        }
    }

    public List<Snippet> searchTop2(String query) {
        double[] qVec = embed(query);
        return chunks.stream()
                .map(c -> new Snippet(c.id(), c.content(), cosine(qVec, c.vector())))
                .sorted(Comparator.comparingDouble(Snippet::score).reversed())
                .limit(2)
                .toList();
    }

    private double[] embed(String text) {
        double[] vec = new double[DIM];
        if (text == null) {
            return vec;
        }
        String norm = text.toLowerCase().replaceAll("\\s+", "");
        if (norm.length() < 2) {
            if (norm.length() == 1) {
                vec[Math.floorMod(norm.charAt(0), DIM)] += 1.0;
            }
            return vec;
        }
        for (int i = 0; i < norm.length() - 1; i++) {
            String bigram = norm.substring(i, i + 2);
            int bucket = Math.floorMod(bigram.hashCode(), DIM);
            vec[bucket] += 1.0;
        }
        return vec;
    }

    private double cosine(double[] a, double[] b) {
        double dot = 0.0, normA = 0.0, normB = 0.0;
        for (int i = 0; i < DIM; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
