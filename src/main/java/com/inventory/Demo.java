package com.inventory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Demo {
    public static void main(String[] args) throws Exception {
        // var (Java 11+)
        var counter = new ThreadSafeCounter();
        counter.increment();
        counter.increment();
        counter.decrement();
        System.out.println("Counter = " + counter.get());

        var repo = new ItemRepository();
        repo.addItem("apple");
        repo.addItem("banana");
        repo.comparePerformance("banana", 5000);


        // In-memory storage
        ItemStorage mem = new InMemoryStorage();
        mem.save(new Item(1, "Laptop", 5, 500));
        mem.save(new Item(2, "Mouse", 10, 15));
        System.out.println("Find 1 in memory: " + mem.findById(1).getName());

        // File-based storage using XML, items.xml
        String path = "items.xml";
        ItemStorage fileStore = new FileBasedStorage(path);
        fileStore.save(new Item(1, "Phone", 3,150));
        fileStore.save(new Item(2, "Keyboard", 7,25));
        System.out.println("Find 2 in file: " + fileStore.findById(2).getName());

        // Java 11 Files.readString / writeString
        Path notes = Path.of("notes.txt");
        Files.writeString(notes, "Inventory notes…I hope I did well.");
        System.out.println("Notes file: " + Files.readString(notes));
    }
}

