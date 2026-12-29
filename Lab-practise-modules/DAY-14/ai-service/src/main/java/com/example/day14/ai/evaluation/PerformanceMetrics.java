package com.example.day14.ai.evaluation;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Component;
@Component
public class PerformanceMetrics {
  private final AtomicInteger successful = new AtomicInteger();
  private final AtomicInteger failed = new AtomicInteger();
  private final AtomicInteger timeouts = new AtomicInteger();
  private final AtomicLong totalExecutionMs = new AtomicLong();
  public synchronized void record(boolean success, long elapsedMs, boolean timeout) {
    if (success) successful.incrementAndGet(); else failed.incrementAndGet();
    if (timeout) timeouts.incrementAndGet();
    totalExecutionMs.addAndGet(elapsedMs);
  }
  public java.util.Map<String,Object> snapshot() {
    int total = successful.get() + failed.get();
    double average = total == 0 ? 0 : (double) totalExecutionMs.get() / total;
    return java.util.Map.of("providerMode","MOCK_DETERMINISTIC","requestProcessingTimeMs",Math.round(average),
      "aiProviderResponseTimeMs","UNKNOWN","totalExecutionTimeMs",totalExecutionMs.get(),
      "successfulRequests",successful.get(),"failedRequests",failed.get(),"timeouts",timeouts.get(),
      "tokenUsage","UNKNOWN","estimatedCost","UNKNOWN");
  }
}
