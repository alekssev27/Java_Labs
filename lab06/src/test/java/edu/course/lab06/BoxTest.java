package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoxTest {
    @Test
    void storesAndReplacesStrings() {
        Box<String> box = new Box<>("cat");
        assertEquals("cat", box.get());

        box.set("dog");
        assertEquals("dog", box.get());
        // box.set(42); // Не скомпилируется: в Box<String> нужна строка.
    }

    @Test
    void storesAndReplacesIntegers() {
        Box<Integer> box = new Box<>(10);
        assertEquals(10, box.get());

        box.set(20);
        assertEquals(20, box.get());
    }
}
