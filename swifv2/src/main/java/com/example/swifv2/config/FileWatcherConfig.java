package com.example.swifv2.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;
import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "file.watcher")
public class FileWatcherConfig {
    
	private List<Path> inputDirs;
    
    private long stabilityCheckIntervalMs;
    
    private int minStableChecks;
    
    private long pollingIntervalMs;

    public FileWatcherConfig() {
    }

    public FileWatcherConfig(List<Path> inputDirs, long stabilityCheckIntervalMs, int minStableChecks, long pollingIntervalMs) {
        this.inputDirs = inputDirs;
        this.stabilityCheckIntervalMs = stabilityCheckIntervalMs;
        this.minStableChecks = minStableChecks;
        this.pollingIntervalMs = pollingIntervalMs;
    }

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

    public long getPollingIntervalMs() {
        return pollingIntervalMs;
    }

    public void setPollingIntervalMs(long pollingIntervalMs) {
        this.pollingIntervalMs = pollingIntervalMs;
    }
}
