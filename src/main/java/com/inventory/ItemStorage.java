package com.inventory;

import java.util.List;

/**
 * Interface defining storage operations for inventory items.
 * Provides methods for CRUD operations on inventory items.
 */
public interface ItemStorage {


    /**         Basic methods        */

    /**
     * Saves an item to the storage.
     * @param item the item to save
     *
     */
    void save(Item item);
    
    /**
     * Finds an item by its unique identifier.
     * @param id the unique identifier of the item
     */
    Item findById(int id);

    /**
     * Deletes an item by its id.
     * @param id the id of the item to delete
     */
    void delete(int id);



}
