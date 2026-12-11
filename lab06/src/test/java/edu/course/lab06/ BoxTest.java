package edu.course.lab06;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class BoxTest {

    @Test
    void shouldStoreAndModifyString() {
        Box<String> stringBox = new Box<>("Initial");
        assertEquals("Initial", stringBox.get());

        stringBox.set("Updated");
        assertEquals("Updated", stringBox.get());

        // Некомпилируемая строка: компилятор запрещает передавать int в Box<String>
        // stringBox.set(123);
    }

    @Test
    void shouldStoreAndModifyInteger() {
        Box<Integer> intBox = new Box<>(42);
        assertEquals(42, intBox.get());

        intBox.set(100);
        assertEquals(100, intBox.get());
    }
}
