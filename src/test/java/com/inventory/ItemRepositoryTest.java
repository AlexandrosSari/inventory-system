package com.inventory;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemRepositoryTest {
    @ParameterizedTest
    @ValueSource(strings = {"apple", "banana", "cherry"})
    void containsBoth(String item) {
        var repo = new ItemRepository();
        repo.addItem(item);
        assertTrue(repo.containsInList(item));
        assertTrue(repo.containsInSet(item));
    }
}
