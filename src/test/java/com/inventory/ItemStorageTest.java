package com.inventory;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ItemStorage Tests")
class ItemStorageTest {
    
    private static Stream<ItemStorage> itemStorageProvider() {
        return Stream.of(
            new InMemoryStorage(),
            new FileBasedStorage("test-inventory.xml")
        );
    }
    
    @ParameterizedTest
    @MethodSource("itemStorageProvider")
    @DisplayName("Should save and retrieve items")
    void shouldSaveAndRetrieveItems(ItemStorage storage) {
        var item = new Item(1, "Test Item", 10, "Test Description", 99.99);
        
        var savedItem = storage.save(item);
        assertNotNull(savedItem);
        assertEquals(item.getId(), savedItem.getId());
        assertEquals(item.getName(), savedItem.getName());
        
        var retrievedItem = storage.findById(1);
        assertTrue(retrievedItem.isPresent());
        assertEquals("Test Item", retrievedItem.get().getName());
    }
    
    @ParameterizedTest
    @MethodSource("itemStorageProvider")
    @DisplayName("Should reject null items")
    void shouldRejectNullItems(ItemStorage storage) {
        assertThrows(IllegalArgumentException.class, () -> storage.save(null));
    }
    
    @ParameterizedTest
    @MethodSource("itemStorageProvider")
    @DisplayName("Should reject invalid items")
    void shouldRejectInvalidItems(ItemStorage storage) {
        var invalidItem = new Item(-1, "", -5); // Invalid ID, blank name, negative quantity
        assertThrows(IllegalArgumentException.class, () -> storage.save(invalidItem));
    }
    
    @ParameterizedTest
    @MethodSource("itemStorageProvider")
    @DisplayName("Should update existing items")
    void shouldUpdateExistingItems(ItemStorage storage) {
        var originalItem = new Item(1, "Original", 10);
        storage.save(originalItem);
        
        var updatedItem = new Item(1, "Updated", 20);
        storage.save(updatedItem);
        
        var retrieved = storage.findById(1);
        assertTrue(retrieved.isPresent());
        assertEquals("Updated", retrieved.get().getName());
        assertEquals(20, retrieved.get().getQuantity());
    }
    
    @ParameterizedTest
    @MethodSource("itemStorageProvider")
    @DisplayName("Should find items by name")
    void shouldFindItemsByName(ItemStorage storage) {
        storage.save(new Item(1, "Laptop Computer", 5));
        storage.save(new Item(2, "Desktop Computer", 3));
        storage.save(new Item(3, "Tablet", 8));
        
        var computerItems = storage.findByName("computer");
        assertEquals(2, computerItems.size());
        assertTrue(computerItems.stream().anyMatch(item -> item.getName().equals("Laptop Computer")));
        assertTrue(computerItems.stream().anyMatch(item -> item.getName().equals("Desktop Computer")));
        
        var laptopItems = storage.findByName("Laptop");
        assertEquals(1, laptopItems.size());
        assertEquals("Laptop Computer", laptopItems.get(0).getName());
    }
    
    @ParameterizedTest
    @MethodSource("itemStorageProvider")
    @DisplayName("Should handle empty name searches")
    void shouldHandleEmptyNameSearches(ItemStorage storage) {
        storage.save(new Item(1, "Test Item", 5));
        
        assertTrue(storage.findByName("").isEmpty());
        assertTrue(storage.findByName("   ").isEmpty());
        assertTrue(storage.findByName(null).isEmpty());
    }
    
    @ParameterizedTest
    @MethodSource("itemStorageProvider")
    @DisplayName("Should find all items")
    void shouldFindAllItems(ItemStorage storage) {
        storage.save(new Item(1, "Item1", 5));
        storage.save(new Item(2, "Item2", 10));
        storage.save(new Item(3, "Item3", 15));
        
        var allItems = storage.findAll();
        assertEquals(3, allItems.size());
    }
    
    @ParameterizedTest
    @MethodSource("itemStorageProvider")
    @DisplayName("Should delete items by ID")
    void shouldDeleteItemsById(ItemStorage storage) {
        storage.save(new Item(1, "Item1", 5));
        storage.save(new Item(2, "Item2", 10));
        
        assertTrue(storage.deleteById(1));
        assertFalse(storage.findById(1).isPresent());
        assertTrue(storage.findById(2).isPresent());
        
        assertFalse(storage.deleteById(1)); // Already deleted
        assertFalse(storage.deleteById(999)); // Non-existent
    }
    
    @ParameterizedTest
    @MethodSource("itemStorageProvider")
    @DisplayName("Should delete items by object")
    void shouldDeleteItemsByObject(ItemStorage storage) {
        var item1 = new Item(1, "Item1", 5);
        var item2 = new Item(2, "Item2", 10);
        
        storage.save(item1);
        storage.save(item2);
        
        assertTrue(storage.delete(item1));
        assertFalse(storage.findById(1).isPresent());
        assertTrue(storage.findById(2).isPresent());
        
        assertFalse(storage.delete(null));
        assertFalse(storage.delete(new Item(999, "NonExistent", 1)));
    }
    
    @ParameterizedTest
    @MethodSource("itemStorageProvider")
    @DisplayName("Should check if items exist")
    void shouldCheckIfItemsExist(ItemStorage storage) {
        storage.save(new Item(1, "Item1", 5));
        
        assertTrue(storage.existsById(1));
        assertFalse(storage.existsById(2));
        assertFalse(storage.existsById(-1));
    }
    
    @ParameterizedTest
    @MethodSource("itemStorageProvider")
    @DisplayName("Should count items correctly")
    void shouldCountItemsCorrectly(ItemStorage storage) {
        assertEquals(0, storage.count());
        
        storage.save(new Item(1, "Item1", 5));
        assertEquals(1, storage.count());
        
        storage.save(new Item(2, "Item2", 10));
        assertEquals(2, storage.count());
        
        storage.deleteById(1);
        assertEquals(1, storage.count());
    }
    
    @ParameterizedTest
    @MethodSource("itemStorageProvider")
    @DisplayName("Should clear all items")
    void shouldClearAllItems(ItemStorage storage) {
        storage.save(new Item(1, "Item1", 5));
        storage.save(new Item(2, "Item2", 10));
        
        storage.clear();
        assertEquals(0, storage.count());
        assertTrue(storage.findAll().isEmpty());
    }
    
    @ParameterizedTest
    @MethodSource("itemStorageProvider")
    @DisplayName("Should update item quantities")
    void shouldUpdateItemQuantities(ItemStorage storage) {
        storage.save(new Item(1, "Item1", 5));
        
        assertTrue(storage.updateQuantity(1, 20));
        var updated = storage.findById(1);
        assertTrue(updated.isPresent());
        assertEquals(20, updated.get().getQuantity());
        
        assertFalse(storage.updateQuantity(999, 10)); // Non-existent item
    }
    
    @ParameterizedTest
    @MethodSource("itemStorageProvider")
    @DisplayName("Should find out of stock items")
    void shouldFindOutOfStockItems(ItemStorage storage) {
        storage.save(new Item(1, "InStock", 5));
        storage.save(new Item(2, "OutOfStock1", 0));
        storage.save(new Item(3, "OutOfStock2", 0));
        storage.save(new Item(4, "InStock2", 10));
        
        var outOfStockItems = storage.findOutOfStockItems();
        assertEquals(2, outOfStockItems.size());
        assertTrue(outOfStockItems.stream().anyMatch(item -> item.getName().equals("OutOfStock1")));
        assertTrue(outOfStockItems.stream().anyMatch(item -> item.getName().equals("OutOfStock2")));
    }
    
    @ParameterizedTest
    @MethodSource("itemStorageProvider")
    @DisplayName("Should find low stock items")
    void shouldFindLowStockItems(ItemStorage storage) {
        storage.save(new Item(1, "HighStock", 50));
        storage.save(new Item(2, "LowStock1", 5));
        storage.save(new Item(3, "LowStock2", 10));
        storage.save(new Item(4, "NoStock", 0));
        
        var lowStockItems = storage.findLowStockItems(10);
        assertEquals(3, lowStockItems.size()); // Items with quantity <= 10
        
        var veryLowStockItems = storage.findLowStockItems(5);
        assertEquals(2, veryLowStockItems.size()); // Items with quantity <= 5
    }
    
    @Test
    @DisplayName("InMemoryStorage should provide statistics")
    void inMemoryStorageShouldProvideStatistics() {
        var storage = new InMemoryStorage();
        
        storage.save(new Item(1, "Item1", 10, "Description1", 100.0));
        storage.save(new Item(2, "Item2", 0, "Description2", 50.0));
        storage.save(new Item(3, "Item3", 5, "Description3", 25.0));
        
        var stats = storage.getStats();
        assertEquals(3, stats.getTotalItems());
        assertEquals(15, stats.getTotalQuantity()); // 10 + 0 + 5
        assertEquals(1125.0, stats.getTotalValue(), 0.01); // (10*100) + (0*50) + (5*25)
        assertEquals(1, stats.getOutOfStockItems());
    }
    
    @Test
    @DisplayName("InMemoryStorage should support bulk operations")
    void inMemoryStorageShouldSupportBulkOperations() {
        var storage = new InMemoryStorage();
        
        var items = List.of(
            new Item(1, "Item1", 10),
            new Item(2, "Item2", 20),
            new Item(3, "Item3", 30)
        );
        
        var savedItems = storage.saveAll(items);
        assertEquals(3, savedItems.size());
        assertEquals(3, storage.count());
        
        var itemIds = storage.getAllItemIds();
        assertTrue(itemIds.contains(1));
        assertTrue(itemIds.contains(2));
        assertTrue(itemIds.contains(3));
    }
    
    @Test
    @DisplayName("FileBasedStorage should persist data to file")
    void fileBasedStorageShouldPersistDataToFile() {
        var testFile = "test-persistence.xml";
        var storage = new FileBasedStorage(testFile);
        
        try {
            storage.save(new Item(1, "Persistent Item", 10));
            assertTrue(storage.fileExists());
            assertTrue(storage.getFileSize() > 0);
            
            // Create new storage instance to test persistence
            var newStorage = new FileBasedStorage(testFile);
            var retrieved = newStorage.findById(1);
            assertTrue(retrieved.isPresent());
            assertEquals("Persistent Item", retrieved.get().getName());
            
        } finally {
            // Clean up test file
            try {
                Files.deleteIfExists(Path.of(testFile));
            } catch (Exception e) {
                // Ignore cleanup errors
            }
        }
    }
    
    @Test
    @DisplayName("FileBasedStorage should handle file operations")
    void fileBasedStorageShouldHandleFileOperations() {
        var testFile = "test-file-ops.xml";
        var storage = new FileBasedStorage(testFile);
        
        try {
            storage.save(new Item(1, "Test Item", 5));
            
            // Test flush operation
            storage.flush();
            assertTrue(storage.fileExists());
            
            // Test reload operation
            storage.save(new Item(2, "Another Item", 10));
            storage.reload();
            assertEquals(2, storage.count());
            
        } finally {
            // Clean up test file
            try {
                Files.deleteIfExists(Path.of(testFile));
            } catch (Exception e) {
                // Ignore cleanup errors
            }
        }
    }
}
