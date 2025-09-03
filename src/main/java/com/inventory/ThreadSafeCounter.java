package com.inventory;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe counter implementation for inventory item counting.
 * This class provides concurrent access to counter operations using AtomicInteger
 * for better performance compared to synchronized methods.
 */
public class ThreadSafeCounter {
    
    private final AtomicInteger count;
    
    /**
     * Creates a new ThreadSafeCounter with initial value of 0.
     */
    public ThreadSafeCounter() {
        this.count = new AtomicInteger(0);
    }
    
    /**
     * Creates a new ThreadSafeCounter with the specified initial value.
     * 
     * @param initialValue the initial count value
     */
    public ThreadSafeCounter(int initialValue) {
        this.count = new AtomicInteger(initialValue);
    }
    
    /**
     * Atomically increments the counter by 1.
     * 
     * @return the updated value after incrementing
     */
    public int increment() {
        return count.incrementAndGet();
    }
    
    /**
     * Atomically decrements the counter by 1.
     * Ensures the counter never goes below 0 (useful for inventory counts).
     * 
     * @return the updated value after decrementing, or 0 if already at 0
     */
    public int decrement() {
        return count.updateAndGet(current -> Math.max(0, current - 1));
    }
    
    /**
     * Gets the current value of the counter.
     * 
     * @return the current count value
     */
    public int get() {
        return count.get();
    }
    
    /**
     * Atomically sets the counter to the given value.
     * 
     * @param newValue the new value to set
     */
    public void set(int newValue) {
        count.set(Math.max(0, newValue));
    }
    
    /**
     * Atomically adds the given value to the current value.
     * 
     * @param delta the value to add
     * @return the updated value after adding
     */
    public int addAndGet(int delta) {
        return count.updateAndGet(current -> Math.max(0, current + delta));
    }
    
    @Override
    public String toString() {
        return "ThreadSafeCounter{count=" + count.get() + "}";
    }
}
