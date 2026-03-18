package com.mercedesbenz.om.common.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;



@Component
@Slf4j
public class MemoryMonitorLogger {
    public void logMemoryUsage(String context){
        Runtime runtime = Runtime.getRuntime();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        long maxMemory = runtime.maxMemory();

        log.info("Memory usage at {}: Used: {}MB, Free: {}MB, Total: {}MB, Max: {}MB",
                context, usedMemory/(1024*1024), freeMemory/(1024*1024), totalMemory/(1024*1024), maxMemory/(1024*1024));

    }
}
