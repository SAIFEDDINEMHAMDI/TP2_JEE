package com.example.swift_mx_mt.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.*;

@Configuration
public class ThreadPoolConfig {

    @Bean("fileWatcherPool")
    public ExecutorService fileWatcherPool() {
        return new ThreadPoolExecutor(
                5,  // corePoolSize
                5,  // maxPoolSize
                0L, // keepAliveTime
                TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(100)
        );
    }

    @Bean("processingPool")
    public ExecutorService processingPool() {
        return new ThreadPoolExecutor(
                4,  // corePoolSize
                8,  // maxPoolSize
                30L, // keepAliveTime
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(1000)
        );
    }

    @Bean
    public ScheduledExecutorService scheduledExecutorService() {
        return Executors.newScheduledThreadPool(2); // Ajuste le nombre de threads selon les besoins
    }
}
