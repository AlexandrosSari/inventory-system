package com.inventory;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

/**
 * File-based implementation of ItemStorage using XML serialization.
 * This implementation persists items to an XML file and is thread-safe.
 * Uses JAXB for XML serialization and deserialization.
 */
public class FileBasedStorage implements ItemStorage {
    
    private final Path filePath;
    private final JAXBContext jaxbContext;
    private final ReadWriteLock lock;
    private final Map<Integer, Item> cache;
    
    /**
     * Creates a new FileBasedStorage instance with the specified file path.
     * 
     * @param filePath the path to the XML file for storage
     * @throws RuntimeException if JAXB context cannot be created
     */
    public FileBasedStorage(String filePath) {
        this.filePath = Paths.get(filePath);
        this.lock = new ReentrantReadWriteLock();
        this.cache = new HashMap<>();
        
        try {
            this.jaxbContext = JAXBContext.newInstance(ItemList.class, Item.class);
            loadFromFile();
        } catch (JAXBException e) {
            throw new RuntimeException("Failed to create JAXB context", e);
        }
    }
    
    /**
     * Creates a new FileBasedStorage instance with default file name.
     */
    public FileBasedStorage() {
        this("inventory.xml");
    }
    
    @Override
    public Item save(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        
        if (!item.isValid()) {
            throw new IllegalArgumentException("Item data is invalid");
        }
        
        lock.writeLock().lock();
        try {
            var itemCopy = copyItem(item);
            cache.put(item.getId(), itemCopy);
            saveToFile();
            return itemCopy;
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    @Override
    public Optional<Item> findById(int id) {
        lock.readLock().lock();
        try {
            var item = cache.get(id);
            return item != null ? Optional.of(copyItem(item)) : Optional.empty();
        } finally {
            lock.readLock().unlock();
        }
    }
    
    @Override
    public List<Item> findByName(String name) {
        if (name == null || name.isBlank()) {
            return new ArrayList<>();
        }
        
        lock.readLock().lock();
        try {
            var searchName = name.strip().toLowerCase(); // Using Java 11 method
            return cache.values().stream()
                    .filter(item -> item.getName().toLowerCase().contains(searchName))
                    .map(this::copyItem)
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }
    
    @Override
    public List<Item> findAll() {
        lock.readLock().lock();
        try {
            return cache.values().stream()
                    .map(this::copyItem)
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }
    
    @Override
    public boolean deleteById(int id) {
        lock.writeLock().lock();
        try {
            var removed = cache.remove(id) != null;
            if (removed) {
                saveToFile();
            }
            return removed;
        } finally {
            lock.writeLock().unlock();
        }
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
        lock.readLock().lock();
        try {
            return cache.containsKey(id);
        } finally {
            lock.readLock().unlock();
        }
    }
    
    @Override
    public int count() {
        lock.readLock().lock();
        try {
            return cache.size();
        } finally {
            lock.readLock().unlock();
        }
    }
    
    @Override
    public void clear() {
        lock.writeLock().lock();
        try {
            cache.clear();
            saveToFile();
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    @Override
    public boolean updateQuantity(int id, int newQuantity) {
        lock.writeLock().lock();
        try {
            var item = cache.get(id);
            if (item != null) {
                item.setQuantity(newQuantity);
                saveToFile();
                return true;
            }
            return false;
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    @Override
    public List<Item> findOutOfStockItems() {
        lock.readLock().lock();
        try {
            return cache.values().stream()
                    .filter(item -> item.getQuantity() == 0)
                    .map(this::copyItem)
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }
    
    @Override
    public List<Item> findLowStockItems(int threshold) {
        lock.readLock().lock();
        try {
            return cache.values().stream()
                    .filter(item -> item.getQuantity() <= threshold)
                    .map(this::copyItem)
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * Loads items from the XML file into the cache.
     */
    private void loadFromFile() {
        lock.writeLock().lock();
        try {
            cache.clear();
            
            if (!Files.exists(filePath)) {
                return; // No file exists yet, start with empty cache
            }
            
            var unmarshaller = jaxbContext.createUnmarshaller();
            var file = filePath.toFile();
            var itemList = (ItemList) unmarshaller.unmarshal(file);
            
            if (itemList != null && itemList.getItems() != null) {
                for (var item : itemList.getItems()) {
                    if (item != null && item.isValid()) {
                        cache.put(item.getId(), item);
                    }
                }
            }
        } catch (JAXBException | RuntimeException e) {
            throw new RuntimeException("Failed to load items from file: " + filePath, e);
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * Saves all cached items to the XML file.
     */
    private void saveToFile() {
        try {
            // Ensure parent directory exists
            var parentDir = filePath.getParent();
            if (parentDir != null && !Files.exists(parentDir)) {
                Files.createDirectories(parentDir);
            }
            
            var marshaller = jaxbContext.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            
            var itemList = new ItemList(new ArrayList<>(cache.values()));
            var file = filePath.toFile();
            marshaller.marshal(itemList, file);
            
        } catch (JAXBException | IOException e) {
            throw new RuntimeException("Failed to save items to file: " + filePath, e);
        }
    }
    
    /**
     * Creates a defensive copy of an item.
     * 
     * @param item the item to copy
     * @return a new Item instance with the same data
     */
    private Item copyItem(Item item) {
        return new Item(item.getId(), item.getName(), item.getQuantity(), 
                       item.getDescription(), item.getPrice());
    }
    
    /**
     * Forces a reload of data from the file.
     * Useful if the file has been modified externally.
     */
    public void reload() {
        loadFromFile();
    }
    
    /**
     * Forces a save of current data to the file.
     */
    public void flush() {
        lock.writeLock().lock();
        try {
            saveToFile();
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * Gets the file path used for storage.
     * 
     * @return the file path
     */
    public Path getFilePath() {
        return filePath;
    }
    
    /**
     * Checks if the storage file exists.
     * 
     * @return true if the file exists
     */
    public boolean fileExists() {
        return Files.exists(filePath);
    }
    
    /**
     * Gets the size of the storage file in bytes.
     * 
     * @return the file size, or 0 if the file doesn't exist
     */
    public long getFileSize() {
        try {
            return Files.exists(filePath) ? Files.size(filePath) : 0;
        } catch (IOException e) {
            return 0;
        }
    }
}
