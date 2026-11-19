package edu.course.lab04;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    @Test
    void valueStoredByOneInstanceIsFoundByAnotherWithSameIsbn() {
        Map<Book, String> shelf = new HashMap<>();

        Book stored = new Book("978-0-13-468599-1", "Effective Java");
        shelf.put(stored, "shelf-A-1");

        // Другой экземпляр, тот же ISBN, даже другой title
        Book lookupKey = new Book("978-0-13-468599-1", "Effective Java (3rd ed.)");

        assertEquals("shelf-A-1", shelf.get(lookupKey),
                "HashMap должен найти значение по равному ключу");
        assertEquals(stored, lookupKey,
                "Книги с одинаковым ISBN должны быть equals");
        assertEquals(stored.hashCode(), lookupKey.hashCode(),
                "Контракт: равные объекты — равные hashCode");
    }

    @Test
    void booksWithDifferentIsbnAreNotEqual() {
        Book a = new Book("111-111", "Book A");
        Book b = new Book("222-222", "Book B");

        assertNotEquals(a, b);
    }

    // Бонус — на защите спросят, добавь сразу
    @Test
    void equalsHandlesNullAndOtherTypes() {
        Book a = new Book("111-111", "Book A");
        assertNotEquals(a, null);
        assertNotEquals(a, "111-111");
    }
}