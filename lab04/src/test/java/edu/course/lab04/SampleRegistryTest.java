package edu.course.lab04;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

class SampleRegistryTest {

    @Test
    void testEqualKeysFindSameValue() {
        SampleRegistry registry = new SampleRegistry();
        SampleId id1 = new SampleId("cats_vs_dogs", 42);
        SampleId id2 = new SampleId("cats_vs_dogs", 42);
        DataSample sample = new DataSample("cat", 128);

        registry.put(id1, sample);

        assertEquals(sample, registry.get(id2));
        assertTrue(registry.containsKey(id2));
    }

    @Test
    void testOverwriteValueKeepsSize() {
        SampleRegistry registry = new SampleRegistry();
        SampleId id1 = new SampleId("dataset", 1);
        SampleId id2 = new SampleId("dataset", 1);
        DataSample first = new DataSample("cat", 64);
        DataSample updated = new DataSample("dog", 128);

        registry.put(id1, first);
        registry.put(id2, updated);

        assertEquals(1, registry.size());
        assertEquals(updated, registry.get(id1));
    }

    @Test
    void testRemoveKey() {
        SampleRegistry registry = new SampleRegistry();
        SampleId id = new SampleId("dataset", 1);
        DataSample sample = new DataSample("cat", 64);

        registry.put(id, sample);
        assertTrue(registry.containsKey(id));

        registry.remove(id);

        assertFalse(registry.containsKey(id));
        assertNull(registry.get(id));
        assertEquals(0, registry.size());
    }

    @Test
    void testCollisionWithSameHashCode() {
        SampleRegistry registry = new SampleRegistry();

        SampleId id1 = new SampleId("A", 1) {
            @Override
            public int hashCode() {
                return 123;
            }
        };
        SampleId id2 = new SampleId("B", 2) {
            @Override
            public int hashCode() {
                return 123;
            }
        };

        DataSample s1 = new DataSample("cat", 10);
        DataSample s2 = new DataSample("dog", 20);

        registry.put(id1, s1);
        registry.put(id2, s2);

        assertEquals(2, registry.size());
        assertEquals(s1, registry.get(id1));
        assertEquals(s2, registry.get(id2));
    }

    @Test
    void testEqualsContractAndNullAndDifferentType() {
        SampleId id1 = new SampleId("dataset", 1);
        SampleId id2 = new SampleId("dataset", 1);
        SampleId id3 = new SampleId("dataset", 1);

        assertTrue(id1.equals(id1));
        assertTrue(id1.equals(id2) && id2.equals(id1));
        assertTrue(id1.equals(id2) && id2.equals(id3) && id1.equals(id3));
        assertEquals(id1.hashCode(), id2.hashCode());

        assertFalse(id1.equals(null));
        assertFalse(id1.equals("какая-то строка"));
    }

    @Test
    void testMutableKeyBreaksHashMap() {
        class MutableKey {
            int value;

            MutableKey(int value) {
                this.value = value;
            }

            @Override
            public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof MutableKey that)) return false;
                return value == that.value;
            }

            @Override
            public int hashCode() {
                return Objects.hash(value);
            }
        }

        Map<MutableKey, String> map = new HashMap<>();
        MutableKey key = new MutableKey(10);
        map.put(key, "Данные");

        assertEquals("Данные", map.get(key));

        key.value = 20;

        assertNull(map.get(key));
    }
}
