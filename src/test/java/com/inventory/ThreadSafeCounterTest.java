package com.inventory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ThreadSafeCounter Tests")
class ThreadSafeCounterTest {
    
    private ThreadSafeCounter counter;
    
    @BeforeEach
    void setUp() {
        counter = new ThreadSafeCounter();
    }
    
    @Test
    @DisplayName("Should initialize with zero by default")
    void shouldInitializeWithZero() {
        assertEquals(0, counter.get());
    }
    
    @ParameterizedTest
    @ValueSource(ints = {1, 5, 10, 100, 1000})
    @DisplayName("Should initialize with specified initial value")
    void shouldInitializeWithSpecifiedValue(int initialValue) {
        var counter = new ThreadSafeCounter(initialValue);
        assertEquals(initialValue, counter.get());
    }
    
    @Test
    @DisplayName("Should increment correctly")
    void shouldIncrement() {
        assertEquals(1, counter.increment());
        assertEquals(1, counter.get());
        
        assertEquals(2, counter.increment());
        assertEquals(2, counter.get());
    }
    
    @Test
    @DisplayName("Should decrement correctly")
    void shouldDecrement() {
        counter.set(10);
        
        assertEquals(9, counter.decrement());
        assertEquals(9, counter.get());
        
        assertEquals(8, counter.decrement());
        assertEquals(8, counter.get());
    }
    
    @Test
    @DisplayName("Should not decrement below zero")
    void shouldNotDecrementBelowZero() {
        assertEquals(0, counter.decrement());
        assertEquals(0, counter.get());
        
        // Multiple decrements should still result in 0
        assertEquals(0, counter.decrement());
        assertEquals(0, counter.decrement());
        assertEquals(0, counter.get());
    }
    
    @Test
    @DisplayName("Should set value correctly")
    void shouldSetValue() {
        counter.set(50);
        assertEquals(50, counter.get());
        
        counter.set(0);
        assertEquals(0, counter.get());
    }
    
    @Test
    @DisplayName("Should not set negative values")
    void shouldNotSetNegativeValues() {
        counter.set(-10);
        assertEquals(0, counter.get());
        
        counter.set(10);
        counter.set(-5);
        assertEquals(0, counter.get());
    }
    
    @ParameterizedTest
    @ValueSource(ints = {1, 5, 10, -5, -10})
    @DisplayName("Should add and get correctly")
    void shouldAddAndGet(int delta) {
        counter.set(10);
        int result = counter.addAndGet(delta);
        int expected = Math.max(0, 10 + delta);
        
        assertEquals(expected, result);
        assertEquals(expected, counter.get());
    }
    
    @Test
    @DisplayName("Should handle concurrent increments correctly")
    void shouldHandleConcurrentIncrements() throws InterruptedException {
        final int numberOfThreads = 10;
        final int incrementsPerThread = 1000;
        
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        
        for (int i = 0; i < numberOfThreads; i++) {
            executor.submit(() -> {
                for (int j = 0; j < incrementsPerThread; j++) {
                    counter.increment();
                }
            });
        }
        
        executor.shutdown();
        assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        
        assertEquals(numberOfThreads * incrementsPerThread, counter.get());
    }
    
    @Test
    @DisplayName("Should handle concurrent decrements correctly")
    void shouldHandleConcurrentDecrements() throws InterruptedException {
        final int numberOfThreads = 10;
        final int decrementsPerThread = 100;
        final int initialValue = numberOfThreads * decrementsPerThread;
        
        counter.set(initialValue);
        
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        
        for (int i = 0; i < numberOfThreads; i++) {
            executor.submit(() -> {
                for (int j = 0; j < decrementsPerThread; j++) {
                    counter.decrement();
                }
            });
        }
        
        executor.shutdown();
        assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        
        assertEquals(0, counter.get());
    }
    
    @Test
    @DisplayName("Should handle mixed concurrent operations")
    void shouldHandleMixedConcurrentOperations() throws InterruptedException {
        final int numberOfThreads = 20;
        final int operationsPerThread = 500;
        
        counter.set(1000);
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        AtomicInteger incrementCount = new AtomicInteger();
        AtomicInteger decrementCount = new AtomicInteger();
        
        for (int i = 0; i < numberOfThreads; i++) {
            final int threadId = i;
            executor.submit(() -> {
                for (int j = 0; j < operationsPerThread; j++) {
                    if (threadId % 2 == 0) {
                        counter.increment();
                        incrementCount.incrementAndGet();
                    } else {
                        counter.decrement();
                        decrementCount.incrementAndGet();
                    }
                }
            });
        }
        
        executor.shutdown();
        assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        
        // Verify that the final count is consistent with operations performed
        int expectedFinalCount = Math.max(0, 1000 + incrementCount.get() - decrementCount.get());
        assertEquals(expectedFinalCount, counter.get());
    }
    
    @RepeatedTest(10)
    @DisplayName("Should handle concurrent operations consistently")
    void shouldHandleConcurrentOperationsConsistently() {
        final int numberOfThreads = 5;
        final int operationsPerThread = 100;
        
        counter.set(500);
        
        var futures = new CompletableFuture[numberOfThreads];
        for (int i = 0; i < numberOfThreads; i++) {
            final int threadId = i;
            futures[i] = CompletableFuture.runAsync(() -> {
                for (int j = 0; j < operationsPerThread; j++) {
                    if (j % 2 == 0) {
                        counter.increment();
                    } else {
                        counter.decrement();
                    }
                }
            });
        }
        
        // Wait for all operations to complete
        CompletableFuture.allOf(futures).join();
        
        // The counter should have a consistent value
        int finalValue = counter.get();
        assertTrue(finalValue >= 0, "Counter should never be negative");
    }
    
    @Test
    @DisplayName("ToString should include current count")
    void toStringShouldIncludeCurrentCount() {
        counter.set(42);
        String result = counter.toString();
        
        assertTrue(result.contains("42"));
        assertTrue(result.contains("ThreadSafeCounter"));
    }
    
    @Test
    @DisplayName("Should handle edge cases")
    void shouldHandleEdgeCases() {
        // Test with Integer.MAX_VALUE - 1 to avoid overflow
        counter.set(Integer.MAX_VALUE - 1);
        assertEquals(Integer.MAX_VALUE, counter.increment());
        
        // Reset and test large negative values
        counter.set(-1000);
        assertEquals(0, counter.get());
    }
}
