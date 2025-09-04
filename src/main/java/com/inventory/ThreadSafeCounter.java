package com.inventory;

import java.util.concurrent.atomic.AtomicInteger;


public class ThreadSafeCounter {
    
    private final AtomicInteger count;  //final field so the reference is immutable.
    
    /**
     * Creates a new ThreadSafeCounter with starting value of 0.
     */
    public ThreadSafeCounter() {
        this.count = new AtomicInteger(0);
    }
    
    /**
     * Creates a new ThreadSafeCounter with the specified  value.
     */
    public ThreadSafeCounter(int initialValue) {
        this.count = new AtomicInteger(initialValue);
    }
    
    /**
     * Atomically increments the counter by 1.
     */
    public int increment() {
        return count.incrementAndGet();
    }
    
    /**
     * Atomically decrements the counter by 1.
     * It never goes below 0.
     */
    public int decrement() {
        return count.updateAndGet(current -> Math.max(0, current - 1));
    }
    
    /**
     * Gets the current value of the counter.
     */
    public int get() {
        return count.get();
    }


    /**         EXTRAS          */

    /**
     * Atomically sets the counter to a specific value.
     */
    public void set(int newValue) {
        count.set(Math.max(0, newValue));
    }
    
    /**
     *  Increases or decreases the given value to the current value.
     */
    public int changeAndGet(int delta) {
        return count.updateAndGet(current -> Math.max(0, current + delta)); // never go below 0.
    }

    
    @Override
    public String toString() {
        return "ThreadSafeCounter{count=" + count.get() + "}";
    }
}
