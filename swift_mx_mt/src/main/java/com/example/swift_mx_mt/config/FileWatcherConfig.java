package com.example.swift_mx_mt.config;

import java.nio.file.Path;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "file.watcher")
public class FileWatcherConfig {
    private List<Path> inputDirs;
    private long stabilityCheckIntervalMs;
    private int minStableChecks;

    private String folderPath;
    private long pollingIntervalMs;

    // Getter à ajouter
    public long getPollingIntervalMs() {
        return pollingIntervalMs;
    }

    // Et aussi un setter si besoin
    public void setPollingIntervalMs(long pollingIntervalMs) {
        this.pollingIntervalMs = pollingIntervalMs;
    }

    // Getters + Setters (liés à application.yml)

    public List<Path> getInputDirs() {
        return inputDirs;
    }

    public void setInputDirs(List<Path> inputDirs) {
        this.inputDirs = inputDirs;
    }

    public long getStabilityCheckIntervalMs() {
        return stabilityCheckIntervalMs;
    }

    public void setStabilityCheckIntervalMs(long stabilityCheckIntervalMs) {
        this.stabilityCheckIntervalMs = stabilityCheckIntervalMs;
    }

    public int getMinStableChecks() {
        return minStableChecks;
    }

    public void setMinStableChecks(int minStableChecks) {
        this.minStableChecks = minStableChecks;
    }


}
