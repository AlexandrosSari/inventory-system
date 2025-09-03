package com.inventory;

import java.util.*;

/**
 * Repository class that demonstrates performance differences between ArrayList and HashSet
 * for contains() operations. This class maintains item names in both data structures
 * for comparison purposes.
 */
public class ItemRepository {
    
    private final List<String> itemList;
    private final Set<String> itemSet;
    
    /**
     * Creates a new ItemRepository with empty collections.
     */
    public ItemRepository() {
        this.itemList = new ArrayList<>();
        this.itemSet = new HashSet<>();
    }
    
    /**
     * Creates a new ItemRepository with initial items.
     * 
     * @param items collection of item names to initialize with
     */
    public ItemRepository(Collection<String> items) {
        this.itemList = new ArrayList<>(items);
        this.itemSet = new HashSet<>(items);
    }
    
    /**
     * Adds an item name to both collections.
     * 
     * @param itemName the name of the item to add
     * @return true if the item was added (not already present in set)
     */
    public boolean addItem(String itemName) {
        if (itemName == null || itemName.isBlank()) {
            return false;
        }
        
        var trimmedName = itemName.strip(); // Using Java 11 String method
        
        // Add to list (allows duplicates)
        itemList.add(trimmedName);
        
        // Add to set (prevents duplicates)
        return itemSet.add(trimmedName);
    }
    
    /**
     * Removes an item name from both collections.
     * 
     * @param itemName the name of the item to remove
     * @return true if the item was removed from the set
     */
    public boolean removeItem(String itemName) {
        if (itemName == null) {
            return false;
        }
        
        var trimmedName = itemName.strip();
        
        // Remove from list (removes first occurrence)
        itemList.remove(trimmedName);
        
        // Remove from set
        return itemSet.remove(trimmedName);
    }
    
    /**
     * Checks if an item exists using ArrayList.
     * 
     * @param itemName the name of the item to search for
     * @return true if the item exists in the list
     */
    public boolean containsInList(String itemName) {
        return itemName != null && itemList.contains(itemName.strip());
    }
    
    /**
     * Checks if an item exists using HashSet.
     * 
     * @param itemName the name of the item to search for
     * @return true if the item exists in the set
     */
    public boolean containsInSet(String itemName) {
        return itemName != null && itemSet.contains(itemName.strip());
    }
    
    /**
     * Gets all unique item names from the set.
     * 
     * @return unmodifiable set of item names
     */
    public Set<String> getUniqueItems() {
        return Collections.unmodifiableSet(itemSet);
    }
    
    /**
     * Gets all item names from the list (may contain duplicates).
     * 
     * @return unmodifiable list of item names
     */
    public List<String> getAllItems() {
        return Collections.unmodifiableList(itemList);
    }
    
    /**
     * Gets the number of unique items.
     * 
     * @return the size of the set
     */
    public int getUniqueItemCount() {
        return itemSet.size();
    }
    
    /**
     * Gets the total number of items (including duplicates).
     * 
     * @return the size of the list
     */
    public int getTotalItemCount() {
        return itemList.size();
    }
    
    /**
     * Compares the performance of contains() operations between ArrayList and HashSet.
     * This method performs multiple searches and measures the time taken.
     * 
     * @param searchItems list of items to search for
     * @param iterations number of times to repeat the search
     * @return PerformanceResult containing timing information
     */
    public PerformanceResult compareContainsPerformance(List<String> searchItems, int iterations) {
        if (searchItems == null || searchItems.isEmpty() || iterations <= 0) {
            return new PerformanceResult(0, 0, 0);
        }
        
        // Warm up the JVM
        for (int i = 0; i < 1000; i++) {
            for (var item : searchItems) {
                containsInList(item);
                containsInSet(item);
            }
        }
        
        // Test ArrayList performance
        long listStartTime = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            for (var item : searchItems) {
                containsInList(item);
            }
        }
        long listEndTime = System.nanoTime();
        long listDuration = listEndTime - listStartTime;
        
        // Test HashSet performance
        long setStartTime = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            for (var item : searchItems) {
                containsInSet(item);
            }
        }
        long setEndTime = System.nanoTime();
        long setDuration = setEndTime - setStartTime;
        
        return new PerformanceResult(listDuration, setDuration, searchItems.size() * iterations);
    }
    
    /**
     * Clears all items from both collections.
     */
    public void clear() {
        itemList.clear();
        itemSet.clear();
    }
    
    /**
     * Result class for performance comparison.
     */
    public static class PerformanceResult {
        private final long listDurationNanos;
        private final long setDurationNanos;
        private final int totalOperations;
        
        public PerformanceResult(long listDurationNanos, long setDurationNanos, int totalOperations) {
            this.listDurationNanos = listDurationNanos;
            this.setDurationNanos = setDurationNanos;
            this.totalOperations = totalOperations;
        }
        
        public long getListDurationNanos() {
            return listDurationNanos;
        }
        
        public long getSetDurationNanos() {
            return setDurationNanos;
        }
        
        public double getListDurationMillis() {
            return listDurationNanos / 1_000_000.0;
        }
        
        public double getSetDurationMillis() {
            return setDurationNanos / 1_000_000.0;
        }
        
        public int getTotalOperations() {
            return totalOperations;
        }
        
        public double getSpeedupFactor() {
            return setDurationNanos > 0 ? (double) listDurationNanos / setDurationNanos : 0.0;
        }
        
        @Override
        public String toString() {
            return String.format("PerformanceResult{" +
                    "ArrayList: %.2f ms, " +
                    "HashSet: %.2f ms, " +
                    "Operations: %d, " +
                    "Speedup: %.2fx}",
                    getListDurationMillis(),
                    getSetDurationMillis(),
                    totalOperations,
                    getSpeedupFactor());
        }
    }
}
