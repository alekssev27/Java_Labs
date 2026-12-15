package edu.course.lab04;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SampleRegistryTest {
    @Test
    void equalInstancesFindAndReplaceOneValue() {
        SampleRegistry registry = new SampleRegistry();
        SampleId firstId = new SampleId("images", 1);
        SampleId equalId = new SampleId("images", 1);
        DataSample first = new DataSample("S-1", "cat");
        DataSample replacement = new DataSample("S-1", "dog");

        assertNull(registry.put(firstId, first));
        assertSame(first, registry.get(equalId));
        assertTrue(registry.containsKey(equalId));
        assertSame(first, registry.put(equalId, replacement));
        assertEquals(1, registry.size());
        assertSame(replacement, registry.remove(firstId));
        assertFalse(registry.containsKey(equalId));
        assertEquals(0, registry.size());
    }

    @Test
    void hashCollisionKeepsDifferentValues() {
        // "Aa" and "BB" have the same String hashCode.
        SampleId firstId = new SampleId("Aa", 1);
        SampleId secondId = new SampleId("BB", 1);
        assertEquals(firstId.hashCode(), secondId.hashCode());
        assertNotEquals(firstId, secondId);

        SampleRegistry registry = new SampleRegistry();
        DataSample first = new DataSample("S-1", "cat");
        DataSample second = new DataSample("S-2", "dog");
        registry.put(firstId, first);
        registry.put(secondId, second);

        assertEquals(2, registry.size());
        assertSame(first, registry.get(firstId));
        assertSame(second, registry.get(secondId));
    }

    @Test
    void keyComparisonRejectsNullAndOtherType() {
        SampleId id = new SampleId("images", 1);
        assertFalse(id.equals(null));
        assertFalse(id.equals("images:1"));
    }

    @Test
    void changingEducationalKeyCanLoseMapEntry() {
        MutableKey key = new MutableKey(1);
        Map<MutableKey, String> map = new HashMap<>();
        map.put(key, "sample");
        assertEquals("sample", map.get(new MutableKey(1)));

        key.number = 2;

        assertNull(map.get(key));
        assertEquals(1, map.size());
    }

    private static final class MutableKey {
        private int number;

        private MutableKey(int number) {
            this.number = number;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof MutableKey key)) {
                return false;
            }
            return number == key.number;
        }

        @Override
        public int hashCode() {
            return number;
        }
    }
}
