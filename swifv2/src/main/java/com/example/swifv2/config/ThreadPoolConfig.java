package com.example.swifv2.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.*;

@Configuration
public class ThreadPoolConfig {
	
	
	//Master 1
	 @Bean("fileWatcherPool")
	    public ScheduledExecutorService fileWatcherPool() {
         // 5 threads pour le file watcher
         return Executors.newScheduledThreadPool(2);
     }
	
	
  //Master 2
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
    
}
