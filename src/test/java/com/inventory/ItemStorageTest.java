package com.inventory;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ItemStorageTest {
    @Test
    void inMemoryCrud() {
        ItemStorage storage = new InMemoryStorage();
        Item item = new Item(42, "Chair", 4,45);
        storage.save(item);

        Item found = storage.findById(42);
        assertNotNull(found);
        assertEquals("Chair", found.getName());

        storage.delete(42);
        assertNull(storage.findById(42));
    }
}
