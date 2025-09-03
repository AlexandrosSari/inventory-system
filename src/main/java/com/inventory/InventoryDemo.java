package com.inventory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Demonstration class showcasing Java 11 features integrated with the inventory system.
 * This class demonstrates various Java 11 features including:
 * - var keyword for local variable type inference
 * - New String methods (isBlank, strip, repeat, lines)
 * - HTTP Client API
 * - Collection.toArray(IntFunction)
 * - Predicate.not()
 */
public class InventoryDemo {
    
    private final ItemStorage storage;
    private final ItemRepository repository;
    private final ThreadSafeCounter totalOperations;
    
    public InventoryDemo(ItemStorage storage) {
        this.storage = storage;
        this.repository = new ItemRepository();
        this.totalOperations = new ThreadSafeCounter();
    }
    
    /**
     * Demonstrates various Java 11 features with the inventory system.
     */
    public void runDemo() {
        System.out.println("=".repeat(60)); // Java 11: String.repeat()
        System.out.println("Java 11 Inventory Management System Demo");
        System.out.println("=".repeat(60));
        
        // Java 11: var keyword for local variable type inference
        var sampleItems = createSampleItems();
        
        // Populate storage and repository
        populateData(sampleItems);
        
        // Demonstrate string operations
        demonstrateStringOperations();
        
        // Demonstrate collection operations
        demonstrateCollectionOperations();
        
        // Demonstrate HTTP client (optional - requires internet)
        demonstrateHttpClient();
        
        // Demonstrate concurrent operations
        demonstrateConcurrentOperations();
        
        // Show final statistics
        showStatistics();
    }
    
    /**
     * Creates sample inventory items for demonstration.
     */
    private List<Item> createSampleItems() {
        // Java 11: var keyword used throughout
        var items = List.of(
            new Item(1, "Laptop Computer", 15, "High-performance laptop", 999.99),
            new Item(2, "Wireless Mouse", 50, "Ergonomic wireless mouse", 29.99),
            new Item(3, "Mechanical Keyboard", 25, "RGB mechanical keyboard", 149.99),
            new Item(4, "Monitor Stand", 0, "Adjustable monitor stand", 79.99),
            new Item(5, "USB Cable", 100, "USB-C charging cable", 19.99),
            new Item(6, "Desk Lamp", 8, "LED desk lamp with touch control", 59.99),
            new Item(7, "Storage Drive", 30, "1TB External SSD", 199.99),
            new Item(8, "Webcam", 0, "4K webcam for streaming", 129.99)
        );
        
        return items;
    }
    
    /**
     * Populates storage and repository with sample data.
     */
    private void populateData(List<Item> items) {
        System.out.println("\nPopulating inventory data...");
        
        for (var item : items) { // Java 11: var in enhanced for loop
            storage.save(item);
            repository.addItem(item.getName());
            totalOperations.increment();
        }
        
        System.out.printf("Added %d items to inventory%n", items.size());
    }
    
    /**
     * Demonstrates Java 11 String methods.
     */
    private void demonstrateStringOperations() {
        System.out.println("\nJava 11 String Operations:");
        
        // Java 11: String.isBlank() and String.strip()
        var testStrings = List.of(
            "  Normal String  ",
            "   ",
            "\t\n",
            "",
            "NonBlankString"
        );
        
        for (var str : testStrings) {
            var isBlank = str.isBlank(); // Java 11 method
            var stripped = str.strip(); // Java 11 method (better than trim())
            System.out.printf("String: '%s' -> isBlank: %s, stripped: '%s'%n", 
                    str, isBlank, stripped);
        }
        
        // Java 11: String.lines()
        var multilineDescription = """
                Product Description:
                - High quality materials
                - Excellent performance
                - Great value
                """;
        
        System.out.println("\nProcessing multi-line description:");
        var lineCount = multilineDescription.lines() // Java 11 method
                .filter(Predicate.not(String::isBlank)) // Java 11: Predicate.not()
                .count();
        
        System.out.printf("Non-blank lines: %d%n", lineCount);
    }
    
    /**
     * Demonstrates collection operations with Java 11 features.
     */
    private void demonstrateCollectionOperations() {
        System.out.println("\nCollection Operations:");
        
        // Find items using various criteria
        var allItems = storage.findAll();
        var inStockItems = allItems.stream()
                .filter(item -> item.getQuantity() > 0)
                .collect(Collectors.toList());
        
        var outOfStockItems = storage.findOutOfStockItems();
        var lowStockItems = storage.findLowStockItems(10);
        
        System.out.printf("Total items: %d%n", allItems.size());
        System.out.printf("In stock: %d%n", inStockItems.size());
        System.out.printf("Out of stock: %d%n", outOfStockItems.size());
        System.out.printf("Low stock (<=10): %d%n", lowStockItems.size());
        
        // Java 11: Collection.toArray(IntFunction)
        var itemNames = allItems.stream()
                .map(Item::getName)
                .toArray(String[]::new);
        
        System.out.printf("Item names array length: %d%n", itemNames.length);
        
        // Performance comparison
        System.out.println("\nPerformance Comparison (ArrayList vs HashSet):");
        var searchItems = List.of("Laptop", "Mouse", "Keyboard", "NonExistent");
        var result = repository.compareContainsPerformance(searchItems, 10000);
        System.out.println(result);
    }
    
    /**
     * Demonstrates Java 11 HTTP Client API.
     */
    private void demonstrateHttpClient() {
        System.out.println("\nJava 11 HTTP Client Demo:");
        
        try {
            // Java 11: HTTP Client API
            var client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();
            
            var request = HttpRequest.newBuilder()
                    .uri(URI.create("https://httpbin.org/json"))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();
            
            System.out.println("Making HTTP request...");
            
            // Synchronous request
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            var statusCode = response.statusCode();
            var body = response.body();
            
            System.out.printf("Status: %d%n", statusCode);
            System.out.printf("Response length: %d characters%n", body.length());
            
            if (statusCode == 200) {
                System.out.println("HTTP request successful!");
            }
            
        } catch (Exception e) {
            System.out.printf("HTTP request failed: %s%n", e.getMessage());
        }
    }
    
    /**
     * Demonstrates concurrent operations with thread-safe components.
     */
    private void demonstrateConcurrentOperations() {
        System.out.println("\nConcurrent Operations Demo:");
        
        var counter = new ThreadSafeCounter(100);
        var futures = new CompletableFuture[10];
        
        // Create multiple concurrent operations
        for (int i = 0; i < 10; i++) {
            var taskId = i;
            futures[i] = CompletableFuture.runAsync(() -> {
                for (int j = 0; j < 5; j++) {
                    if (ThreadLocalRandom.current().nextBoolean()) {
                        var newValue = counter.increment();
                        System.out.printf("Task %d: Incremented to %d%n", taskId, newValue);
                    } else {
                        var newValue = counter.decrement();
                        System.out.printf("Task %d: Decremented to %d%n", taskId, newValue);
                    }
                    totalOperations.increment();
                    
                    try {
                        Thread.sleep(10); // Small delay to see interleaving
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            });
        }
        
        // Wait for all tasks to complete
        CompletableFuture.allOf(futures).join();
        
        System.out.printf("Final counter value: %d%n", counter.get());
    }
    
    /**
     * Shows final system statistics.
     */
    private void showStatistics() {
        System.out.println("\nFinal Statistics:");
        
        if (storage instanceof InMemoryStorage) {
            var memoryStorage = (InMemoryStorage) storage;
            var stats = memoryStorage.getStats();
            System.out.println(stats);
        } else {
            System.out.printf("Total items in storage: %d%n", storage.count());
        }
        
        System.out.printf("Total operations performed: %d%n", totalOperations.get());
        System.out.printf("Unique items in repository: %d%n", repository.getUniqueItemCount());
        System.out.printf("Total items in repository: %d%n", repository.getTotalItemCount());
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("Demo completed successfully!");
        System.out.println("=".repeat(60));
    }
    
    /**
     * Main method to run the demonstration.
     */
    public static void main(String[] args) {
        System.out.println("Starting Java 11 Inventory System Demo...");
        
        // Choose storage implementation
        ItemStorage storage;
        if (args.length > 0 && "file".equals(args[0])) {
            storage = new FileBasedStorage("demo-inventory.xml");
            System.out.println("Using FileBasedStorage");
        } else {
            storage = new InMemoryStorage();
            System.out.println("Using InMemoryStorage");
        }
        
        var demo = new InventoryDemo(storage);
        demo.runDemo();
    }
}
