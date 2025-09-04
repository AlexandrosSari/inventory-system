package com.inventory;

import java.util.Map;
import java.util.HashMap;
import java.util.List;


public class InMemoryStorage implements ItemStorage{

    private final Map<Integer, Item> storage = new HashMap<>();

    /**     Basic methods       */
    @Override
    public void save(Item item) {
        storage.put(item.getId(),item);
    }

    @Override
    public Item findById(int id) {
        return storage.get(id);
    }

    @Override
    public void delete(int id) {
        storage.remove(id);
    }

}
