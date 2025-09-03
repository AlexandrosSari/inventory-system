package com.inventory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory implementation of ItemStorage using a concurrent HashMap.
 * This implementation is thread-safe and stores items in memory.
 * Data is lost when the application terminates.
 */
public class InMemoryStorage implements ItemStorage {
    
    private final Map<Integer, Item> items;
    
    /**
     * Creates a new InMemoryStorage instance.
     */
    public InMemoryStorage() {
        this.items = new ConcurrentHashMap<>();
    }
    
    @Override
    public Item save(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        
        if (!item.isValid()) {
            throw new IllegalArgumentException("Item data is invalid");
        }
        
        // Create a copy to avoid external modifications
        var itemCopy = new Item(item.getId(), item.getName(), item.getQuantity(), 
                               item.getDescription(), item.getPrice());
        
        items.put(item.getId(), itemCopy);
        return itemCopy;
    }
    
    @Override
    public Optional<Item> findById(int id) {
        var item = items.get(id);
        return item != null ? Optional.of(copyItem(item)) : Optional.empty();
    }
    
    @Override
    public List<Item> findByName(String name) {
        if (name == null || name.isBlank()) {
            return new ArrayList<>();
        }
        
        var searchName = name.strip().toLowerCase();
        return items.values().stream()
                .filter(item -> item.getName().toLowerCase().contains(searchName))
                .map(this::copyItem)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Item> findAll() {
        return items.values().stream()
                .map(this::copyItem)
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean deleteById(int id) {
        return items.remove(id) != null;
    }
    
    @Override
    public boolean delete(Item item) {
        if (item == null) {
            return false;
        }
        return deleteById(item.getId());
    }
    
    @Override
    public boolean existsById(int id) {
        return items.containsKey(id);
    }
    
    @Override
    public int count() {
        return items.size();
    }
    
    @Override
    public void clear() {
        items.clear();
    }
    
    @Override
    public boolean updateQuantity(int id, int newQuantity) {
        var item = items.get(id);
        if (item != null) {
            item.setQuantity(newQuantity);
            return true;
        }
        return false;
    }
    
    @Override
    public List<Item> findOutOfStockItems() {
        return items.values().stream()
                .filter(item -> item.getQuantity() == 0)
                .map(this::copyItem)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Item> findLowStockItems(int threshold) {
        return items.values().stream()
                .filter(item -> item.getQuantity() <= threshold)
                .map(this::copyItem)
                .collect(Collectors.toList());
    }
    
    /**
     * Creates a defensive copy of an item to prevent external modifications.
     * 
     * @param item the item to copy
     * @return a new Item instance with the same data
     */
    private Item copyItem(Item item) {
        return new Item(item.getId(), item.getName(), item.getQuantity(), 
                       item.getDescription(), item.getPrice());
    }
    
    /**
     * Gets a snapshot of all item IDs currently in storage.
     * 
     * @return a set of all item IDs
     */
    public Set<Integer> getAllItemIds() {
        return new HashSet<>(items.keySet());
    }
    
    /**
     * Bulk save operation for multiple items.
     * 
     * @param itemsToSave collection of items to save
     * @return list of successfully saved items
     */
    public List<Item> saveAll(Collection<Item> itemsToSave) {
        if (itemsToSave == null || itemsToSave.isEmpty()) {
            return new ArrayList<>();
        }
        
        return itemsToSave.stream()
                .filter(Objects::nonNull)
                .filter(Item::isValid)
                .map(this::save)
                .collect(Collectors.toList());
    }
    
    /**
     * Gets storage statistics.
     * 
     * @return StorageStats containing information about the storage
     */
    public StorageStats getStats() {
        var totalItems = items.size();
        var totalQuantity = items.values().stream()
                .mapToInt(Item::getQuantity)
                .sum();
        var totalValue = items.values().stream()
                .mapToDouble(Item::getTotalValue)
                .sum();
        var outOfStockCount = (int) items.values().stream()
                .filter(item -> item.getQuantity() == 0)
                .count();
        
        return new StorageStats(totalItems, totalQuantity, totalValue, outOfStockCount);
    }
    
    /**
     * Statistics about the storage.
     */
    public static class StorageStats {
        private final int totalItems;
        private final int totalQuantity;
        private final double totalValue;
        private final int outOfStockItems;
        
        public StorageStats(int totalItems, int totalQuantity, double totalValue, int outOfStockItems) {
            this.totalItems = totalItems;
            this.totalQuantity = totalQuantity;
            this.totalValue = totalValue;
            this.outOfStockItems = outOfStockItems;
        }
        
        public int getTotalItems() { return totalItems; }
        public int getTotalQuantity() { return totalQuantity; }
        public double getTotalValue() { return totalValue; }
        public int getOutOfStockItems() { return outOfStockItems; }
        
        @Override
        public String toString() {
            return String.format("StorageStats{items=%d, quantity=%d, value=%.2f, outOfStock=%d}",
                    totalItems, totalQuantity, totalValue, outOfStockItems);
        }
    }
}
