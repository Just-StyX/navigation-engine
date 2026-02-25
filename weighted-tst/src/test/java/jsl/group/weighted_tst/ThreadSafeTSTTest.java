package jsl.group.weighted_tst;

import org.junit.jupiter.api.Test;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class ThreadSafeTSTTest {
    @Test
    void stressTestConcurrentBoostAndSearch() throws InterruptedException {
        ThreadSafeWeightedTST tst = new ThreadSafeWeightedTST();
        tst.insert("apple", 10, "/url1");

        int numThreads = 100;
        int operationsPerThread = 500;

        // This latch acts as a "starting gun" for all threads
        CountDownLatch startLatch = new CountDownLatch(1);
        // This latch waits for all threads to finish
        CountDownLatch finishLatch = new CountDownLatch(numThreads);

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        AtomicInteger totalSuccess = new AtomicInteger(0);

        for (int i = 0; i < numThreads; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await(); // Wait for the "gun"
                    for (int j = 0; j < operationsPerThread; j++) {
                        // Mix of reads (autocomplete) and writes (incrementWeight)
                        if (ThreadLocalRandom.current().nextBoolean()) {
                            tst.autocomplete("ap", 5);
                        } else {
                            tst.incrementWeight("apple");
                        }
                    }
                    totalSuccess.incrementAndGet();
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    finishLatch.countDown();
                }
            });
        }

        long startTime = System.currentTimeMillis();
        startLatch.countDown(); // Start all threads at once!

        // Wait for them to finish (with a 10s safety timeout)
        boolean finished = finishLatch.await(10, TimeUnit.SECONDS);
        long duration = System.currentTimeMillis() - startTime;

        assertTrue(finished, "Test timed out - potential deadlock!");
        assertEquals(numThreads, totalSuccess.get(), "Some threads failed during stress test");

        System.out.println("Stress test completed in " + duration + "ms");
        System.out.println("Final weight of 'apple': " + tst.getAllWordsWithDetails().get("apple").weight());

        executor.shutdown();
    }
}

