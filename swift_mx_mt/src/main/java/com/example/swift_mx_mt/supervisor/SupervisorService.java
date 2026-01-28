package com.example.swift_mx_mt.supervisor;

import com.example.swift_mx_mt.supervisor.masters.Master1FileWatcher;
import com.example.swift_mx_mt.supervisor.masters.Master2Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;


import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Service
public class SupervisorService {

	private static final Logger log = LoggerFactory.getLogger(SupervisorService.class);
	private final Master1FileWatcher fileWatcher;
	private final Master2Processor taskProcessor;

	
	private final ExecutorService master1Pool; // Pool utilisé par Master1
	
	private final ExecutorService processingPool; // Pool utilisé par Master2

	public SupervisorService(Master1FileWatcher fileWatcher, Master2Processor taskProcessor,
			@Qualifier("processingPool") ExecutorService processingPool, @Qualifier("fileWatcherPool") ExecutorService master1Pool) {
		this.fileWatcher = fileWatcher;
		this.taskProcessor = taskProcessor;
		this.processingPool = processingPool;
		this.master1Pool = master1Pool;
	}

	@PostConstruct
	public void start() {

		fileWatcher.start();

		taskProcessor.start();

	}

	@Scheduled(fixedDelay = 60000)
	public void monitorMasters() {
	    if (master1Pool instanceof ThreadPoolExecutor m1Executor
	            && processingPool instanceof ThreadPoolExecutor m2Executor) {
	        
	        log.info("== Thread Pool Monitoring ==");
	        log.info("Master1 Active Threads: {}", m1Executor.getActiveCount());
	        log.info("Master2 Active Threads: {}", m2Executor.getActiveCount());

	        // Si Master1 semble inactif
	        if (!fileWatcher.isAlive() || m1Executor.getActiveCount() == 0) {
	            log.warn("Master1 semble inactif. Tentative de redémarrage...");
	            fileWatcher.restart();
	        }

	        // Si Master2 semble inactif
	        if (!taskProcessor.isAlive() || m2Executor.getActiveCount() == 0) {
	            log.warn("Master2 semble inactif. Tentative de redémarrage...");
	            taskProcessor.restart();
	        }
	    } else {
	        log.warn("Les pools ne sont pas des instances de ThreadPoolExecutor.");
	    }
	}

}
