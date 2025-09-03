package com.inventory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ItemRepository Tests")
class ItemRepositoryTest {
    
    private ItemRepository repository;
    
    @BeforeEach
    void setUp() {
        repository = new ItemRepository();
    }
    
    @Test
    @DisplayName("Should initialize empty repository")
    void shouldInitializeEmptyRepository() {
        assertEquals(0, repository.getUniqueItemCount());
        assertEquals(0, repository.getTotalItemCount());
        assertTrue(repository.getUniqueItems().isEmpty());
        assertTrue(repository.getAllItems().isEmpty());
    }
    
    @Test
    @DisplayName("Should initialize repository with items")
    void shouldInitializeRepositoryWithItems() {
        var initialItems = Arrays.asList("Item1", "Item2", "Item3");
        var repository = new ItemRepository(initialItems);
        
        assertEquals(3, repository.getUniqueItemCount());
        assertEquals(3, repository.getTotalItemCount());
        assertTrue(repository.containsInSet("Item1"));
        assertTrue(repository.containsInList("Item1"));
    }
    
    @Test
    @DisplayName("Should add items correctly")
    void shouldAddItems() {
        assertTrue(repository.addItem("Laptop"));
        assertEquals(1, repository.getUniqueItemCount());
        assertEquals(1, repository.getTotalItemCount());
        
        assertTrue(repository.addItem("Mouse"));
        assertEquals(2, repository.getUniqueItemCount());
        assertEquals(2, repository.getTotalItemCount());
    }
    
    @Test
    @DisplayName("Should handle duplicate items correctly")
    void shouldHandleDuplicateItems() {
        assertTrue(repository.addItem("Laptop"));
        assertFalse(repository.addItem("Laptop")); // Second addition should return false
        
        assertEquals(1, repository.getUniqueItemCount()); // Set size remains 1
        assertEquals(2, repository.getTotalItemCount());  // List size is 2
    }
    
    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t\n", " \t \n "})
    @DisplayName("Should reject blank item names")
    void shouldRejectBlankItemNames(String blankName) {
        assertFalse(repository.addItem(blankName));
        assertEquals(0, repository.getUniqueItemCount());
        assertEquals(0, repository.getTotalItemCount());
    }
    
    @Test
    @DisplayName("Should reject null item names")
    void shouldRejectNullItemNames() {
        assertFalse(repository.addItem(null));
        assertEquals(0, repository.getUniqueItemCount());
        assertEquals(0, repository.getTotalItemCount());
    }
    
    @Test
    @DisplayName("Should strip whitespace from item names")
    void shouldStripWhitespaceFromItemNames() {
        assertTrue(repository.addItem("  Laptop  "));
        assertTrue(repository.containsInSet("Laptop"));
        assertTrue(repository.containsInList("Laptop"));
        
        // Adding the same item without whitespace should be detected as duplicate
        assertFalse(repository.addItem("Laptop"));
    }
    
    @Test
    @DisplayName("Should remove items correctly")
    void shouldRemoveItems() {
        repository.addItem("Laptop");
        repository.addItem("Mouse");
        repository.addItem("Laptop"); // Duplicate
        
        assertTrue(repository.removeItem("Laptop"));
        assertEquals(1, repository.getUniqueItemCount()); // Set size reduced
        assertEquals(1, repository.getTotalItemCount());  // List size reduced (one occurrence removed)
        
        assertFalse(repository.containsInSet("Laptop"));
    }
    
    @Test
    @DisplayName("Should return false when removing non-existent items")
    void shouldReturnFalseWhenRemovingNonExistentItems() {
        assertFalse(repository.removeItem("NonExistent"));
        assertFalse(repository.removeItem(null));
    }
    
    @ParameterizedTest
    @CsvSource({
        "Laptop, laptop, true",
        "MOUSE, mouse, true",
        "KeyBoard, keyboard, true",
        "Monitor, screen, false"
    })
    @DisplayName("Should find items case-insensitively in both structures")
    void shouldFindItemsCaseInsensitively(String stored, String searched, boolean shouldFind) {
        repository.addItem(stored);
        
        assertEquals(shouldFind, repository.containsInList(searched));
        assertEquals(shouldFind, repository.containsInSet(searched));
    }
    
    @Test
    @DisplayName("Should handle contains checks with null and blank values")
    void shouldHandleContainsChecksWithNullAndBlankValues() {
        repository.addItem("Laptop");
        
        assertFalse(repository.containsInList(null));
        assertFalse(repository.containsInSet(null));
        assertFalse(repository.containsInList(""));
        assertFalse(repository.containsInSet(""));
        assertFalse(repository.containsInList("   "));
        assertFalse(repository.containsInSet("   "));
    }
    
    @Test
    @DisplayName("Should clear all items")
    void shouldClearAllItems() {
        repository.addItem("Item1");
        repository.addItem("Item2");
        repository.addItem("Item1"); // Duplicate
        
        repository.clear();
        
        assertEquals(0, repository.getUniqueItemCount());
        assertEquals(0, repository.getTotalItemCount());
        assertTrue(repository.getUniqueItems().isEmpty());
        assertTrue(repository.getAllItems().isEmpty());
    }
    
    @Test
    @DisplayName("Should return unmodifiable collections")
    void shouldReturnUnmodifiableCollections() {
        repository.addItem("Item1");
        
        var uniqueItems = repository.getUniqueItems();
        var allItems = repository.getAllItems();
        
        assertThrows(UnsupportedOperationException.class, () -> uniqueItems.add("NewItem"));
        assertThrows(UnsupportedOperationException.class, () -> allItems.add("NewItem"));
    }
    
    @Test
    @DisplayName("Should demonstrate performance difference")
    void shouldDemonstratePerformanceDifference() {
        // Add many items to repository
        for (int i = 0; i < 1000; i++) {
            repository.addItem("Item" + i);
        }
        
        var searchItems = Arrays.asList("Item0", "Item500", "Item999", "NonExistent");
        var result = repository.compareContainsPerformance(searchItems, 1000);
        
        assertNotNull(result);
        assertTrue(result.getTotalOperations() > 0);
        assertTrue(result.getListDurationNanos() >= 0);
        assertTrue(result.getSetDurationNanos() >= 0);
        
        // HashSet should generally be faster for contains operations
        // Note: This may not always be true for very small datasets due to JVM optimizations
        System.out.println("Performance result: " + result);
    }
    
    @Test
    @DisplayName("Should handle empty search list in performance comparison")
    void shouldHandleEmptySearchListInPerformanceComparison() {
        var result = repository.compareContainsPerformance(List.of(), 100);
        
        assertEquals(0, result.getTotalOperations());
        assertEquals(0, result.getListDurationNanos());
        assertEquals(0, result.getSetDurationNanos());
    }
    
    @Test
    @DisplayName("Should handle null and invalid parameters in performance comparison")
    void shouldHandleInvalidParametersInPerformanceComparison() {
        var searchItems = Arrays.asList("Item1", "Item2");
        
        var nullResult = repository.compareContainsPerformance(null, 100);
        assertEquals(0, nullResult.getTotalOperations());
        
        var zeroIterationsResult = repository.compareContainsPerformance(searchItems, 0);
        assertEquals(0, zeroIterationsResult.getTotalOperations());
        
        var negativeIterationsResult = repository.compareContainsPerformance(searchItems, -10);
        assertEquals(0, negativeIterationsResult.getTotalOperations());
    }
    
    @Test
    @DisplayName("PerformanceResult should provide meaningful information")
    void performanceResultShouldProvideMeaningfulInformation() {
        var result = new ItemRepository.PerformanceResult(1_000_000L, 500_000L, 1000);
        
        assertEquals(1_000_000L, result.getListDurationNanos());
        assertEquals(500_000L, result.getSetDurationNanos());
        assertEquals(1000, result.getTotalOperations());
        assertEquals(1.0, result.getListDurationMillis(), 0.001);
        assertEquals(0.5, result.getSetDurationMillis(), 0.001);
        assertEquals(2.0, result.getSpeedupFactor(), 0.001);
        
        String resultString = result.toString();
        assertTrue(resultString.contains("ArrayList"));
        assertTrue(resultString.contains("HashSet"));
        assertTrue(resultString.contains("1000"));
        assertTrue(resultString.contains("2.00x"));
    }
    
    @Test
    @DisplayName("Should handle large datasets efficiently")
    void shouldHandleLargeDatasetsEfficiently() {
        // Add a large number of items
        var startTime = System.currentTimeMillis();
        for (int i = 0; i < 10000; i++) {
            repository.addItem("Item" + i);
        }
        var endTime = System.currentTimeMillis();
        
        assertEquals(10000, repository.getUniqueItemCount());
        assertEquals(10000, repository.getTotalItemCount());
        
        // Should complete within reasonable time (adjust threshold as needed)
        assertTrue(endTime - startTime < 5000, "Adding 10000 items took too long: " + (endTime - startTime) + "ms");
        
        // Test searching in large dataset
        assertTrue(repository.containsInSet("Item5000"));
        assertTrue(repository.containsInList("Item5000"));
        assertFalse(repository.containsInSet("Item10000")); // Out of bounds
    }
}
