package com.example.swift_mx_mt.monitoring.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;

import com.example.swift_mx_mt.models.param.ScDetectionFile;
import com.example.swift_mx_mt.services.MtTaskQueue;
import org.springframework.stereotype.Service;


@Service
public class MonitoringService {

    private final MtTaskQueue mtTaskQueue;
    private final ExecutorService fileWatcherPool;
    private final ExecutorService processingPool;

    public MonitoringService (MtTaskQueue mtTaskQueue,ExecutorService fileWatcherPool,ExecutorService processingPool) {
        this.mtTaskQueue =mtTaskQueue;
        this.fileWatcherPool =fileWatcherPool;
        this.processingPool = processingPool;

    }

    public int getMtQueueSize() {
        return mtTaskQueue.size();
    }

    public List<ScDetectionFile> getPendingFiles() {
        return mtTaskQueue.getAll(); // Crée cette méthode dans MtTaskQueue
    }

    public Map<String, Object> getThreadPoolStats() {
        Map<String, Object> stats = new HashMap<>();

        if (fileWatcherPool instanceof ThreadPoolExecutor fw) {
            stats.put("fileWatcherPool_active", fw.getActiveCount());
            stats.put("fileWatcherPool_queueSize", fw.getQueue().size());
        }

        if (processingPool instanceof ThreadPoolExecutor proc) {
            stats.put("processingPool_active", proc.getActiveCount());
            stats.put("processingPool_queueSize", proc.getQueue().size());
        }

        return stats;
    }

}
