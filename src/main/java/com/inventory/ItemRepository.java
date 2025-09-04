package com.inventory;

import java.util.*;


public class ItemRepository {
    
    private final List<String> itemList;
    private final Set<String> itemSet;
    
    /**
     * Empty constructor
     */
    public ItemRepository() {
        this.itemList = new ArrayList<>();
        this.itemSet = new HashSet<>();
    }
    
    /**
     * Creates a new ItemRepository with initial items.
     */
    public ItemRepository(Collection<String> items) {
        this.itemList = new ArrayList<>(items);
        this.itemSet = new HashSet<>(items);
    }
    
    /**
     * Adds an item name to both collections.
     */
    public boolean addItem(String itemName) {
        if (itemName == null || itemName.isBlank()) {
            return false;
        }
        var trimmedName = itemName.strip(); // avoiding unnecessary duplicates with blanks and spaces

        itemList.add(trimmedName);

        // Adds the name if it is not already added and returns true.
        // if name is already added then it returns false.
        return itemSet.add(trimmedName);
    }
    
    /**
     * Removes an item name from both collections.
     */
    public boolean removeItem(String itemName) {
        if (itemName == null) {
            return false;
        }
        
        var trimmedName = itemName.strip();

        itemList.remove(trimmedName);

        return itemSet.remove(trimmedName);
    }
    
    /**
     * Checks if an item exists using ArrayList.
     */
    public boolean containsInList(String itemName) {
        if (itemName!=null && itemList.contains(itemName.strip())){
            return true;
        }
        return false;
    }
    
    /**
     * Checks if an item exists using HashSet.
     */
    public boolean containsInSet(String itemName) {
        if (itemName!=null && itemSet.contains(itemName.strip())){
            return true;
        } return false;
    }



    /** This method compares the performance of contains() in both Arraylist and HastSet structure.
     * * @param amount the amount to increase the quantity by
     * */
    public void comparePerformance(String name, int iterations){



        //Performance for Arraylist
        long listStart = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            containsInList(name);
        }
        long listDuration = System.nanoTime() - listStart;
        long listTime = listDuration / iterations;


        //Performance for Set
        long setStart = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            containsInSet(name);
        }
        long setDuration = System.nanoTime() - setStart;
        long setTime = setDuration / iterations;

        System.out.println("ArrayList avg time in "+ iterations + " iterations: " + listTime + " ns");
        System.out.println("HashSet avg time in "+ iterations +" iterations: " + setTime + " ns");


        //Long.compare() returns 0 if listTime equals setTime, < 0 if listTime < setTime and > 0 if listTIme > setTime
        if (Long.compare(listTime, setTime)<0){
            System.out.println("Better performance goes to Arraylist with avg time "+Math.min(listTime,setTime)+" ns and difference "+Math.abs(listTime - setTime)+" ns.");
        } else if (Long.compare(listTime,setTime)>0) {
            System.out.println("Better performance goes to HashSet with avg time "+Math.min(listTime,setTime)+" ns and difference "+Math.abs(listTime - setTime)+" ns.");
        }else System.out.println("The performance is equally good with avg time "+listTime+" for both.");



    }



    /**             EXTRAS              */

    /**
     * Gets the number of unique items.(all items in itemSet because HashSet has no duplicates)
     */
    public int getUniqueItemCount() {
        return itemSet.size();
    }

    /**
     * Gets the total number of items (all items in itemList).
     */
    public int getTotalItemCount() {
        return itemList.size();
    }

    /**
     * Clears all items from both collections.
     */
    public void clear() {
        itemList.clear();
        itemSet.clear();
    }

    @Override
    public String toString() {
        return "ItemRepository{" +
                "totalItems=" + getTotalItemCount() +
                ", uniqueItems=" + getUniqueItemCount() +
                ", allItems=" + itemList +
                ", uniqueSet=" + itemSet +
                '}';
    }


}
