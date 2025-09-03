package com.inventory;

import jakarta.xml.bind.annotation.*;
import java.util.Objects;

/**
 * Represents an inventory item with XML serialization capabilities.
 * This class uses JAXB annotations for XML serialization and deserialization.
 */
@XmlRootElement(name = "item")
@XmlAccessorType(XmlAccessType.FIELD)
public class Item {
    
    @XmlAttribute(name = "id")
    private int id;
    
    @XmlElement(name = "name", required = true)
    private String name;
    
    @XmlElement(name = "quantity")
    private int quantity;
    
    @XmlElement(name = "description")
    private String description;
    
    @XmlElement(name = "price")
    private double price;
    
    /**
     * Default constructor required for JAXB.
     */
    public Item() {
        // Default constructor for JAXB
    }
    
    /**
     * Creates a new Item with the specified parameters.
     * 
     * @param id the unique identifier for the item
     * @param name the name of the item
     * @param quantity the quantity of the item in inventory
     */
    public Item(int id, String name, int quantity) {
        this.id = id;
        this.name = name;
        this.quantity = Math.max(0, quantity); // Ensure non-negative quantity
        this.description = "";
        this.price = 0.0;
    }
    
    /**
     * Creates a new Item with all parameters.
     * 
     * @param id the unique identifier for the item
     * @param name the name of the item
     * @param quantity the quantity of the item in inventory
     * @param description the description of the item
     * @param price the price of the item
     */
    public Item(int id, String name, int quantity, String description, double price) {
        this.id = id;
        this.name = name;
        this.quantity = Math.max(0, quantity);
        this.description = description != null ? description : "";
        this.price = Math.max(0.0, price); // Ensure non-negative price
    }
    
    // Getters and Setters
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = Math.max(0, quantity);
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description != null ? description : "";
    }
    
    public double getPrice() {
        return price;
    }
    
    public void setPrice(double price) {
        this.price = Math.max(0.0, price);
    }
    
    /**
     * Increases the quantity by the specified amount.
     * 
     * @param amount the amount to increase the quantity by
     */
    public void increaseQuantity(int amount) {
        if (amount > 0) {
            this.quantity += amount;
        }
    }
    
    /**
     * Decreases the quantity by the specified amount.
     * Ensures quantity never goes below 0.
     * 
     * @param amount the amount to decrease the quantity by
     * @return true if the full amount was decremented, false if limited by available quantity
     */
    public boolean decreaseQuantity(int amount) {
        if (amount <= 0) {
            return false;
        }
        
        if (amount <= this.quantity) {
            this.quantity -= amount;
            return true;
        } else {
            this.quantity = 0;
            return false;
        }
    }
    
    /**
     * Checks if the item is in stock (quantity > 0).
     * 
     * @return true if the item is in stock
     */
    public boolean isInStock() {
        return quantity > 0;
    }
    
    /**
     * Gets the total value of this item (quantity * price).
     * 
     * @return the total value
     */
    public double getTotalValue() {
        return quantity * price;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        var item = (Item) obj; // Using var keyword (Java 11)
        return id == item.id &&
               quantity == item.quantity &&
               Double.compare(item.price, price) == 0 &&
               Objects.equals(name, item.name) &&
               Objects.equals(description, item.description);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, name, quantity, description, price);
    }
    
    @Override
    public String toString() {
        return String.format("Item{id=%d, name='%s', quantity=%d, description='%s', price=%.2f}", 
                id, name, quantity, description, price);
    }
    
    /**
     * Creates a copy of this item with a new ID.
     * 
     * @param newId the ID for the new item
     * @return a new Item instance with the specified ID
     */
    public Item copyWithNewId(int newId) {
        return new Item(newId, this.name, this.quantity, this.description, this.price);
    }
    
    /**
     * Validates the item's data.
     * 
     * @return true if the item has valid data
     */
    public boolean isValid() {
        return id >= 0 && 
               name != null && !name.isBlank() && // Using Java 11 String method
               quantity >= 0 && 
               price >= 0.0;
    }
}
