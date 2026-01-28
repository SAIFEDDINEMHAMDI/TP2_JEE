package com.example.swifv2.models.param;

import java.io.Serializable;
import java.nio.file.Path;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
/**
 * Contexte partagé entre workers - Survit aux reprises sur erreur
 */
public class ProcessingContext implements Serializable {
    
    // Identifiants clés
    private Long detectionFileId;      // FK vers sc_detect_file
    private Long mtFileId;             // FK vers sc_mt_file
    private Long mxFileId;             // FK vers sc_mx_file
    
    // Chemins fichiers (non persistés en BDD)
    private transient Path originalFilePath;
    private transient Path xmlOutputPath;
    
    // État du workflow
    private String currentStep;        // "MT_PARSING", "MX_CONVERSION", etc.
    private String status;             // "IN_PROGRESS", "FAILED", "COMPLETED"
    private String errorCode;          // Code d'erreur standardisé
    
    // Métadonnées dynamiques
    private Map<String, Object> metaData = new ConcurrentHashMap<>();
    
    // Timestamps
    private Instant startTime;
    private Instant lastUpdated;

    //=== Méthodes de gestion d'état ===//
    
    public void transitionTo(String nextStep) {
        this.currentStep = nextStep;
        this.lastUpdated = Instant.now();
        this.metaData.put("prevStep", this.currentStep);
    }

    public void failProcessing(String errorCode, String message) {
        this.status = "FAILED";
        this.errorCode = errorCode;
        this.metaData.put("errorDetail", message);
    }

    public void completeProcessing() {
        this.status = "COMPLETED";
        this.lastUpdated = Instant.now();
    }

    //=== Méthodes utilitaires ===//
    
    public <T> T getMetaData(String key, Class<T> type) {
        return type.cast(metaData.get(key));
    }

    public void trackPerformance(String metricName, long durationMs) {
        metaData.compute("perfMetrics", (k, v) -> {
            Map<String, Long> metrics = (v == null) ? new HashMap<>() : (Map<String, Long>) v;
            metrics.put(metricName, durationMs);
            return metrics;
        });
    }

    //=== Pattern Builder ===//
    
    public static Builder builder(Long detectionFileId) {
        return new Builder(detectionFileId);
    }

    public static class Builder {
        private final ProcessingContext context;

        public Builder(Long detectionFileId) {
            this.context = new ProcessingContext();
            this.context.detectionFileId = detectionFileId;
            this.context.startTime = Instant.now();
        }

        public Builder withOriginalFile(Path path) {
            context.originalFilePath = path;
            return this;
        }

        public Builder withInitialStep(String step) {
            context.currentStep = step;
            return this;
        }

        public ProcessingContext build() {
            context.status = "IN_PROGRESS";
            return context;
        }
    }
}
