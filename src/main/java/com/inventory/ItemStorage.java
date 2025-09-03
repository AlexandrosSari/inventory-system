package com.inventory;

import java.util.List;
import java.util.Optional;

/**
 * Interface defining storage operations for inventory items.
 * Provides methods for CRUD operations on inventory items.
 */
public interface ItemStorage {
    
    /**
     * Saves an item to the storage.
     * If an item with the same ID exists, it will be updated.
     * 
     * @param item the item to save
     * @return the saved item, or null if the operation failed
     * @throws IllegalArgumentException if the item is null or invalid
     */
    Item save(Item item);
    
    /**
     * Finds an item by its unique identifier.
     * 
     * @param id the unique identifier of the item
     * @return an Optional containing the item if found, empty otherwise
     */
    Optional<Item> findById(int id);
    
    /**
     * Finds items by name (case-insensitive partial match).
     * 
     * @param name the name to search for
     * @return a list of items matching the name
     */
    List<Item> findByName(String name);
    
    /**
     * Retrieves all items from the storage.
     * 
     * @return a list of all items
     */
    List<Item> findAll();
    
    /**
     * Deletes an item by its unique identifier.
     * 
     * @param id the unique identifier of the item to delete
     * @return true if the item was deleted, false if not found
     */
    boolean deleteById(int id);
    
    /**
     * Deletes the specified item from storage.
     * 
     * @param item the item to delete
     * @return true if the item was deleted, false if not found
     */
    boolean delete(Item item);
    
    /**
     * Checks if an item with the specified ID exists.
     * 
     * @param id the unique identifier to check
     * @return true if an item with the ID exists
     */
    boolean existsById(int id);
    
    /**
     * Gets the total number of items in storage.
     * 
     * @return the count of items
     */
    int count();
    
    /**
     * Removes all items from the storage.
     */
    void clear();
    
    /**
     * Updates the quantity of an item.
     * 
     * @param id the unique identifier of the item
     * @param newQuantity the new quantity to set
     * @return true if the item was updated, false if not found
     */
    boolean updateQuantity(int id, int newQuantity);
    
    /**
     * Finds items that are out of stock (quantity = 0).
     * 
     * @return a list of items that are out of stock
     */
    List<Item> findOutOfStockItems();
    
    /**
     * Finds items that are low in stock (quantity <= threshold).
     * 
     * @param threshold the stock threshold
     * @return a list of items with low stock
     */
    List<Item> findLowStockItems(int threshold);
}
