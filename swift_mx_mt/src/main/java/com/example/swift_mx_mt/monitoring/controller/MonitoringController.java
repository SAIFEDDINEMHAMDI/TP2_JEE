package com.example.swift_mx_mt.monitoring.controller;

import java.util.HashMap;
import java.util.Map;

import com.example.swift_mx_mt.monitoring.service.MonitoringService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/admin/monitoring")
public class MonitoringController {
    private final MonitoringService monitoringService;

    public MonitoringController(MonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    @GetMapping("/queue")
    public Map<String, Object> queueStatus() {
        Map<String, Object> result = new HashMap<>();
        result.put("queueSize", monitoringService.getMtQueueSize());
        result.put("pendingFiles", monitoringService.getPendingFiles());
        return result;
    }

    @GetMapping("/threads")
    public Map<String, Object> threadPoolStatus() {
        return monitoringService.getThreadPoolStats();
    }
}
