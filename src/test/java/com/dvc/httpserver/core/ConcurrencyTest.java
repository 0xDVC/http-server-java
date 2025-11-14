package com.dvc.httpserver.core;

import com.dvc.httpserver.config.Configuration;
import com.dvc.httpserver.config.ConfigurationManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class ConcurrencyTest {
    private static final int PORT = 4501;
    private static final int CONCURRENT_REQUESTS = 100;
    private static final int REQUESTS_PER_THREAD = 10;
    private ServerListenerThread server;

    @BeforeEach
    public void setUp() throws IOException {
        Configuration testConfig = new Configuration(PORT, 1000, "src/main/resources/webroot");
        ConfigurationManager.getInstance().setConfiguration(testConfig);
        server = new ServerListenerThread(PORT, 1000);
        server.start();
        
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @AfterEach
    public void tearDown() {
        if (server != null) {
            server.shutdown();
        }
    }

    @Test
    public void testConcurrentRequests() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(50);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);
        List<Future<?>> futures = new ArrayList<>();
        
        long startTime = System.currentTimeMillis();
        
        for (int i = 0; i < CONCURRENT_REQUESTS; i++) {
            Future<?> future = executor.submit(() -> {
                for (int j = 0; j < REQUESTS_PER_THREAD; j++) {
                    try {
                        URL url = URI.create("http://localhost:" + PORT).toURL();
                        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                        conn.setRequestMethod("GET");
                        conn.setConnectTimeout(5000);
                        conn.setReadTimeout(5000);
                        
                        int responseCode = conn.getResponseCode();
                        if (responseCode == 200 || responseCode == 404) {
                            successCount.incrementAndGet();
                        } else {
                            failureCount.incrementAndGet();
                        }
                        conn.disconnect();
                    } catch (Exception e) {
                        failureCount.incrementAndGet();
                    }
                }
            });
            futures.add(future);
        }
        
        for (Future<?> future : futures) {
            future.get(30, TimeUnit.SECONDS);
        }
        
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        executor.shutdown();
        
        int totalRequests = CONCURRENT_REQUESTS * REQUESTS_PER_THREAD;
        System.out.println("\n=== Concurrency Test Results ===");
        System.out.println("Total requests: " + totalRequests);
        System.out.println("Successful: " + successCount.get());
        System.out.println("Failed: " + failureCount.get());
        System.out.println("Duration: " + duration + "ms");
        System.out.println("Requests/sec: " + (totalRequests * 1000.0 / duration));
        System.out.println("Success rate: " + (successCount.get() * 100.0 / totalRequests) + "%");
        
        assertTrue(successCount.get() > totalRequests * 0.9, 
            "At least 90% of requests should succeed");
        assertTrue(duration < 10000, 
            "All requests should complete within 10 seconds");
    }
}

