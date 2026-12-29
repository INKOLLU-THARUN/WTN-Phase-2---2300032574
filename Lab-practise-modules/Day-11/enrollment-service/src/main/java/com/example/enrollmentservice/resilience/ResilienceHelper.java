package com.example.enrollmentservice.resilience;

import io.github.resilience4j.timelimiter.*;
import java.time.Duration;
import java.util.concurrent.*;
import org.springframework.stereotype.Component;

@Component
public class ResilienceHelper {
    public <T> T executeWithTimeLimiter(Callable<T> task, Duration timeout) throws Exception {
        TimeLimiterConfig config = TimeLimiterConfig.custom().timeoutDuration(timeout).build();
        TimeLimiter limiter = TimeLimiter.of("enrollmentTimeLimiter", config);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            return limiter.executeFutureSupplier(() -> executor.submit(task));
        } finally {
            executor.shutdownNow();
        }
    }
}
