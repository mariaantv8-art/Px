package edu.course.lab06;

import org.junit.jupiter.api.Test;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;

class StackTest {

    @Test
    void shouldWorkWithStringsAccordingToLifo() {
        Stack<String> stack = new Stack<>();
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());

        stack.push("first");
        stack.push("second");
        assertFalse(stack.isEmpty());
        assertEquals(2, stack.size());

        assertEquals("second", stack.peek());
        assertEquals(2, stack.size());

        assertEquals("second", stack.pop());
        assertEquals("first", stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void shouldWorkWithSampleObjects() {
        Stack<Sample> stack = new Stack<>();
        Sample s1 = new Sample("id-1", "cat", "cam1", 10, SampleStatus.READY);
        Sample s2 = new Sample("id-2", "dog", "cam2", 20, SampleStatus.PROCESSING);

        stack.push(s1);
        stack.push(s2);

        assertEquals(s2, stack.peek());
        assertEquals(s2, stack.pop());
        assertEquals(s1, stack.pop());
    }

    @Test
    void shouldThrowExceptionWhenNullPushedOrEmptyAccessed() {
        Stack<Integer> stack = new Stack<>();

        assertThrows(IllegalArgumentException.class, () -> stack.push(null));
        assertThrows(NoSuchElementException.class, stack::pop);
        assertThrows(NoSuchElementException.class, stack::peek);
    }
}
