# Simple Inventory Management System

A comprehensive Java 11 inventory management system that demonstrates key Java concepts including thread safety, collection performance, XML serialization, interfaces, and modern Java features.

## 🎯 Project Overview

This project is a step-by-step implementation of an inventory management system designed to showcase essential Java programming concepts:

- **Thread-Safe Operations**: Concurrent-safe inventory counting
- **Collection Performance**: ArrayList vs HashSet performance comparison
- **XML Serialization**: JAXB-based data persistence
- **Interface Design**: Pluggable storage implementations
- **Java 11 Features**: Modern language features and APIs
- **Unit Testing**: Comprehensive test coverage with JUnit 5
- **Maven Build**: Professional build and dependency management

## 🚀 Getting Started

### Prerequisites

- **Java 11** or higher
- **Maven 3.6+**
- **IntelliJ IDEA** (recommended IDE)
- **Git** for version control

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/simple-inventory-system.git
   cd simple-inventory-system
   ```

2. **Build the project**
   ```bash
   mvn clean compile
   ```

3. **Run tests**
   ```bash
   mvn test
   ```

4. **Run the demo application**
   ```bash
   # Using InMemoryStorage (default)
   mvn exec:java -Dexec.mainClass="com.inventory.InventoryDemo"
   
   # Using FileBasedStorage
   mvn exec:java -Dexec.mainClass="com.inventory.InventoryDemo" -Dexec.args="file"
   ```

## 📋 Project Structure

```
simple-inventory-system/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── inventory/
│   │               ├── InventoryDemo.java          # Main demo application
│   │               ├── ThreadSafeCounter.java      # Thread-safe counter (Part 1)
│   │               ├── ItemRepository.java         # ArrayList vs HashSet demo (Part 2)
│   │               ├── Item.java                   # XML serializable item class (Part 3)
│   │               ├── ItemList.java               # XML wrapper for item lists
│   │               ├── ItemStorage.java            # Storage interface (Part 4)
│   │               ├── InMemoryStorage.java        # In-memory implementation
│   │               └── FileBasedStorage.java       # XML file implementation
│   └── test/
│       └── java/
│           └── com/
│               └── inventory/
│                   ├── ThreadSafeCounterTest.java  # Counter tests
│                   ├── ItemRepositoryTest.java     # Repository tests
│                   └── ItemStorageTest.java        # Storage tests
├── pom.xml                                        # Maven configuration
├── README.md                                      # This file
└── .gitignore                                     # Git ignore rules
```

## 🔧 Core Components

### Part 1: ThreadSafeCounter
Thread-safe counter implementation using `AtomicInteger` for concurrent inventory operations.

**Features:**
- Atomic increment/decrement operations
- Non-negative value guarantee
- High-performance concurrent access

```java
ThreadSafeCounter counter = new ThreadSafeCounter(100);
int newValue = counter.increment(); // Thread-safe increment
int currentValue = counter.get();   // Get current value
```

### Part 2: ItemRepository (ArrayList vs HashSet)
Performance comparison between different collection types for item storage.

**Features:**
- Dual storage in ArrayList and HashSet
- Performance benchmarking for `contains()` operations
- Demonstrates O(n) vs O(1) lookup complexity

```java
ItemRepository repository = new ItemRepository();
repository.addItem("Laptop");
PerformanceResult result = repository.compareContainsPerformance(searchItems, iterations);
```

### Part 3: XML Serialization with JAXB
Complete XML serialization support for inventory items.

**Features:**
- JAXB annotations for XML mapping
- Automatic XML generation and parsing
- Support for complex item attributes

```xml
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<items>
    <item id="1">
        <name>Laptop Computer</name>
        <quantity>15</quantity>
        <description>High-performance laptop</description>
        <price>999.99</price>
    </item>
</items>
```

### Part 4: Storage Interface Design
Pluggable storage architecture with multiple implementations.

**Implementations:**
- **InMemoryStorage**: Fast, volatile storage using ConcurrentHashMap
- **FileBasedStorage**: Persistent XML-based storage with thread-safe operations

```java
ItemStorage storage = new InMemoryStorage();
// or
ItemStorage storage = new FileBasedStorage("inventory.xml");

Item item = new Item(1, "Laptop", 10, "Gaming laptop", 1299.99);
storage.save(item);
Optional<Item> retrieved = storage.findById(1);
```

### Part 5: Java 11 Features
Modern Java language features integrated throughout the codebase.

**Featured Java 11 Enhancements:**
- `var` keyword for local type inference
- New String methods (`isBlank()`, `strip()`, `repeat()`, `lines()`)
- HTTP Client API for modern networking
- `Predicate.not()` for cleaner stream operations
- Enhanced collection methods

## 🧪 Testing

The project includes comprehensive test coverage using JUnit 5:

### Test Features
- **Parameterized Tests**: Test multiple implementations with same test cases
- **Concurrent Testing**: Verify thread safety under load
- **Performance Testing**: Validate collection performance characteristics
- **Integration Testing**: End-to-end storage persistence testing

### Running Tests

```bash
# Run all tests
mvn test

# Run with verbose output
mvn test -Dtest.verbose=true

# Run specific test class
mvn test -Dtest=ThreadSafeCounterTest

# Generate test coverage report
mvn jacoco:report
```

## 📊 Performance Benchmarks

The system includes built-in performance comparison tools:

### Collection Performance
- ArrayList `contains()`: O(n) linear search
- HashSet `contains()`: O(1) hash lookup
- Benchmark results show HashSet typically 10-100x faster for large datasets

### Concurrent Operations
- ThreadSafeCounter handles thousands of concurrent operations
- FileBasedStorage maintains consistency under concurrent access
- InMemoryStorage provides optimal performance for high-throughput scenarios

## 🔄 Usage Examples

### Basic Inventory Operations

```java
// Create storage
ItemStorage storage = new InMemoryStorage();

// Add items
storage.save(new Item(1, "Laptop", 10, "Gaming laptop", 1499.99));
storage.save(new Item(2, "Mouse", 50, "Wireless mouse", 29.99));

// Search operations
List<Item> computers = storage.findByName("laptop");
List<Item> lowStock = storage.findLowStockItems(5);
List<Item> outOfStock = storage.findOutOfStockItems();

// Update inventory
storage.updateQuantity(1, 8); // Reduce laptop quantity

// Statistics
System.out.println("Total items: " + storage.count());
```

### Thread-Safe Operations

```java
ThreadSafeCounter inventory = new ThreadSafeCounter(100);

// Multiple threads can safely modify the counter
CompletableFuture.runAsync(() -> {
    for (int i = 0; i < 50; i++) {
        inventory.decrement(); // Safe concurrent decrement
    }
});

CompletableFuture.runAsync(() -> {
    for (int i = 0; i < 25; i++) {
        inventory.increment(); // Safe concurrent increment
    }
});
```

### Performance Comparison

```java
ItemRepository repository = new ItemRepository();
// Add 10,000 items
for (int i = 0; i < 10000; i++) {
    repository.addItem("Item" + i);
}

// Compare search performance
List<String> searchItems = List.of("Item5000", "Item9999", "NonExistent");
PerformanceResult result = repository.compareContainsPerformance(searchItems, 1000);

System.out.println(result); 
// Output: PerformanceResult{ArrayList: 45.23 ms, HashSet: 0.42 ms, Operations: 3000, Speedup: 107.69x}
```

## 🛠️ Build and Deployment

### Maven Commands

```bash
# Clean and compile
mvn clean compile

# Run tests
mvn test

# Package JAR
mvn package

# Install to local repository
mvn install

# Generate documentation
mvn javadoc:javadoc
```

### IDE Setup (IntelliJ IDEA)

1. **Import Project**
   - File → Open → Select project directory
   - Choose "Import as Maven project"

2. **Configure JDK**
   - File → Project Structure → Project → Project SDK → Java 11

3. **Enable Annotations Processing**
   - File → Settings → Build, Execution, Deployment → Compiler → Annotation Processors
   - Check "Enable annotation processing"

4. **Run Configuration**
   - Run → Edit Configurations → Add New → Application
   - Main class: `com.inventory.InventoryDemo`

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 Code Style

The project follows standard Java conventions:
- **Indentation**: 4 spaces
- **Line Length**: 120 characters maximum
- **Naming**: camelCase for variables/methods, PascalCase for classes
- **Documentation**: Javadoc for all public APIs

## 🔍 Troubleshooting

### Common Issues

**Build fails with "Java version" error:**
```bash
# Check Java version
java -version
# Should show Java 11 or higher

# Set JAVA_HOME if needed
export JAVA_HOME=/path/to/java11
```

**Tests fail with "HTTP request timeout":**
- Check internet connection for HTTP Client demo
- The HTTP demo is optional and won't affect core functionality

**FileBasedStorage permission errors:**
- Ensure write permissions in project directory
- Check antivirus software isn't blocking file creation

## 📚 Learning Objectives

This project demonstrates:

1. **Concurrency**: Thread-safe programming with atomic operations
2. **Data Structures**: Performance characteristics of different collections
3. **Serialization**: XML data persistence and marshalling
4. **Interface Design**: Abstraction and implementation separation
5. **Modern Java**: Language evolution and new API features
6. **Testing**: Comprehensive test strategies and JUnit 5 features
7. **Build Tools**: Maven dependency management and build lifecycle

## 🎓 Educational Value

Perfect for:
- **Java Learning**: Comprehensive coverage of core Java concepts
- **Interview Preparation**: Common programming patterns and data structures
- **Code Reviews**: Well-documented, professional-quality code
- **Architecture Study**: Clean separation of concerns and SOLID principles

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🙏 Acknowledgments

- Java community for excellent documentation and best practices
- JUnit team for comprehensive testing framework
- Maven contributors for reliable build tooling
- IntelliJ IDEA team for outstanding IDE support

---

**Happy Coding!** 🚀

For questions, issues, or contributions, please visit the [GitHub repository](https://github.com/yourusername/simple-inventory-system).
