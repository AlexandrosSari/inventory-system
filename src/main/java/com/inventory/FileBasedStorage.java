package com.inventory;

import java.util.ArrayList;
import java.util.List;

public class FileBasedStorage implements ItemStorage {
    private final String filePath;

    public FileBasedStorage(String filePath) {
        this.filePath = filePath;
    }

    public void save(Item item) {
        try {
            ItemListWrapper wrapper = XmlUtil.loadFromXml(filePath);
            List<Item> items = new ArrayList<>(wrapper.getItems());

            // Remove old item with same ID (if exists)
            items.removeIf(i -> i.getId() == item.getId());

            // Add new/updated item
            items.add(item);

            // Save back to XML
            XmlUtil.saveToXml(new ItemListWrapper(items), filePath);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save item", e);
        }
    }

    public Item findById(int id) {
        try {
            // Load all items from the XML file into a wrapper object
            ItemListWrapper wrapper = XmlUtil.loadFromXml(filePath);

            /*** Search the list of items
             1. Convert the list into a stream (pipeline of data)
             2. Keep only items where the ID matches the one we’re searching for
             3. Get the first matching item (if any)
             4. If none is found, return null instead of throwing an exception
             */
            return wrapper.getItems().stream()
                    .filter(i -> i.getId() == id)// condition: item ID equals given id
                    .findFirst()                        // take the first match (if exists)
                    .orElseThrow(() ->                  // return null if not found
                            new RuntimeException("Item with ID " + id + " not found in file: " + filePath));
        } catch (Exception e) {

            /** If there’s an error loading the XML (e.g. file missing or corrupted),
            * wrap the original exception in a RuntimeException with a custom message
             * */
            throw new RuntimeException("Failed to read items", e);
        }
    }


    public void delete(int id) {
        try {
            ItemListWrapper wrapper = XmlUtil.loadFromXml(filePath);
            List<Item> items = new ArrayList<>(wrapper.getItems());

            // Remove item by ID
            items.removeIf(i -> i.getId() == id);

            // Save updated list back
            XmlUtil.saveToXml(new ItemListWrapper(items), filePath);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete item", e);
        }
    }
}
