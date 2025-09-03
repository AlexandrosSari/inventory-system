package com.inventory;

import jakarta.xml.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Wrapper class for serializing a list of items to XML.
 * This class is used to create a proper XML root element when serializing multiple items.
 */
@XmlRootElement(name = "items")
@XmlAccessorType(XmlAccessType.FIELD)
public class ItemList {
    
    @XmlElement(name = "item")
    private List<Item> items;
    
    /**
     * Default constructor required for JAXB.
     */
    public ItemList() {
        this.items = new ArrayList<>();
    }
    
    /**
     * Creates an ItemList with the specified items.
     * 
     * @param items the list of items
     */
    public ItemList(List<Item> items) {
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
    }
    
    /**
     * Gets the list of items.
     * 
     * @return the list of items
     */
    public List<Item> getItems() {
        return items;
    }
    
    /**
     * Sets the list of items.
     * 
     * @param items the list of items to set
     */
    public void setItems(List<Item> items) {
        this.items = items != null ? items : new ArrayList<>();
    }
    
    /**
     * Adds an item to the list.
     * 
     * @param item the item to add
     */
    public void addItem(Item item) {
        if (item != null) {
            items.add(item);
        }
    }
    
    /**
     * Removes an item from the list.
     * 
     * @param item the item to remove
     * @return true if the item was removed
     */
    public boolean removeItem(Item item) {
        return items.remove(item);
    }
    
    /**
     * Gets the number of items.
     * 
     * @return the number of items
     */
    public int size() {
        return items.size();
    }
    
    /**
     * Checks if the list is empty.
     * 
     * @return true if the list is empty
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }
    
    /**
     * Clears all items from the list.
     */
    public void clear() {
        items.clear();
    }
}
