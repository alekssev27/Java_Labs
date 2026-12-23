package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class StackTest {
    @Test
    void startsEmptyAndRejectsRemovalOrPeek() {
        Stack<String> stack = new Stack<>();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
        assertThrows(NoSuchElementException.class, stack::peek);
        assertThrows(NoSuchElementException.class, stack::pop);
        assertTrue(stack.isEmpty());
    }

    @Test
    void returnsStringsInReverseInsertionOrder() {
        Stack<String> stack = new Stack<>();
        stack.push("first");
        stack.push("second");
        stack.push("third");

        assertFalse(stack.isEmpty());
        assertEquals(3, stack.size());
        assertEquals("third", stack.peek());
        assertEquals(3, stack.size());
        assertEquals("third", stack.pop());
        assertEquals("second", stack.pop());
        assertEquals("first", stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void worksWithIntegersAndCanBeReused() {
        Stack<Integer> stack = new Stack<>();
        stack.push(10);
        stack.push(20);

        assertEquals(20, stack.pop());
        assertEquals(10, stack.pop());
        stack.push(30);
        assertEquals(30, stack.peek());
        assertEquals(1, stack.size());
    }

    @Test
    void rejectsNullWithoutChangingExistingValues() {
        Stack<String> stack = new Stack<>();
        stack.push("kept");

        assertThrows(IllegalArgumentException.class, () -> stack.push(null));

        assertEquals(1, stack.size());
        assertEquals("kept", stack.peek());
    }
}
