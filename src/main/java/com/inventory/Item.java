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
    
    @XmlElement(name = "name")
    private String name;
    
    @XmlElement(name = "quantity")
    private int quantity;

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
    public Item(int id, String name, int quantity, double price) {
        this.id = id;
        this.name = name;
        this.quantity = Math.max(0, quantity); // Ensure non-negative quantity
        this.price = price;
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

    public double getPrice() {return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }



    /**         EXTRAS       */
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
     * @return true if the full amount was decremented, false if reached 0.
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

}
