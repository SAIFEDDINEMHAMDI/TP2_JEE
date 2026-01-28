package com.example.swifv2.models.param;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;



public class FileTask {
    private Long detectionFileId;
    private transient Path filePath;
    private String currentStage;

    // Map thread-safe pour le contexte partagé
    private final Map<String, Object> context = new ConcurrentHashMap<>();

    // Getters et Setters
	/*
	 * public Long getDetectionFileId() { return detectionFileId; }
	 * 
	 * public void setDetectionFileId(Long detectionFileId) { this.detectionFileId =
	 * detectionFileId; }
	 * 
	 * public Path getFilePath() { return filePath; }
	 * 
	 * public void setFilePath(Path filePath) { this.filePath = filePath; }
	 */
	/*
	 * public String getCurrentStage() { return currentStage; }
	 * 
	 * public void setCurrentStage(String currentStage) { this.currentStage =
	 * currentStage; }
	 */
    // Méthodes utilitaires pour le contexte
    public void putContext(String key, Object value) {
        context.put(key, value);
    }

    public <T> T getContext(String key, Class<T> type) {
        return type.cast(context.get(key));
    }

    public Map<String, Object> getContext() {
        return context;
    }

    public FileTask() {
    }

    public FileTask(Long detectionFileId, Path filePath, String currentStage) {
        this.detectionFileId = detectionFileId;
        this.filePath = filePath;
        this.currentStage = currentStage;
    }

    public Long getDetectionFileId() {
        return detectionFileId;
    }

    public void setDetectionFileId(Long detectionFileId) {
        this.detectionFileId = detectionFileId;
    }

    public Path getFilePath() {
        return filePath;
    }

    public void setFilePath(Path filePath) {
        this.filePath = filePath;
    }

    public String getCurrentStage() {
        return currentStage;
    }

    public void setCurrentStage(String currentStage) {
        this.currentStage = currentStage;
    }
}
