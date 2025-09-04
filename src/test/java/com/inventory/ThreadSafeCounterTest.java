package com.inventory;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ThreadSafeCounterTest {
    @Test
    void basicIncDec() {
        var c = new ThreadSafeCounter();
        c.increment(); c.increment(); c.decrement();
        assertEquals(1, c.get());
    }
}
