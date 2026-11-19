package edu.course.lab04;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

class SampleRegistryTest {

    @Test
    void testEqualKeysFindSameValue() {
        SampleRegistry registry = new SampleRegistry();
        SampleId id1 = new SampleId("cats_vs_dogs", 42);
        SampleId id2 = new SampleId("cats_vs_dogs", 42); // Логически равный ключ

        registry.put(id1, 1.5);
        assertEquals(1.5, registry.get(id2)); // Достаем по второму ключу
    }

    @Test
    void testOverwriteValueKeepsSize() {
        SampleRegistry registry = new SampleRegistry();
        SampleId id1 = new SampleId("dataset", 1);
        SampleId id2 = new SampleId("dataset", 1);

        registry.put(id1, 10.0);
        registry.put(id2, 20.0); // Перезаписываем

        assertEquals(1, registry.size()); // Размер не увеличился
        assertEquals(20.0, registry.get(id1)); // Значение обновилось
    }

    @Test
    void testCollisionWithDifferentKeys() {
        SampleRegistry registry = new SampleRegistry();
        
        // Создаем два разных ключа
        SampleId id1 = new SampleId("A", 1);
        SampleId id2 = new SampleId("B", 2);

        registry.put(id1, 100.0);
        registry.put(id2, 200.0);

        assertEquals(2, registry.size()); // Оба лежат в таблице
        assertEquals(100.0, registry.get(id1)); 
        assertEquals(200.0, registry.get(id2)); 
    }

    @Test
    void testEqualsWithNullAndDifferentType() {
        SampleId id = new SampleId("dataset", 1);
        assertFalse(id.equals(null));
        assertFalse(id.equals("какая-то строка"));
    }

    @Test
    void testMutableKeyBreaksHashMap() {
        // Класс с изменяемым полем (для эксперимента)
        class MutableKey {
            int value;
            MutableKey(int value) { this.value = value; }
            @Override
            public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof MutableKey)) return false;
                return value == ((MutableKey) o).value;
            }
            @Override
            public int hashCode() { return Objects.hash(value); }
        }

        Map<MutableKey, String> map = new HashMap<>();
        MutableKey key = new MutableKey(10);
        map.put(key, "Данные");

        assertEquals("Данные", map.get(key)); // Пока ключ не изменен - все ок

        key.value = 20; // ИЗМЕНЯЕМ КЛЮЧ!

        // Теперь поиск не работает
        assertNull(map.get(key)); 
    }
} 
