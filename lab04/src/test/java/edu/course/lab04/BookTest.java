package edu.course.lab04;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {
    @Test
    void equalIsbnFindsSameMapValueDespiteDifferentTitle() {
        Map<Book, String> books = new HashMap<>();
        Book first = new Book("978-1", "First title");
        Book second = new Book("978-1", "Another title");

        books.put(first, "available");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals("available", books.get(second));
    }

    @Test
    void differentIsbnIsNotEqual() {
        assertNotEquals(new Book("978-1", "Same title"),
                new Book("978-2", "Same title"));
    }
}
