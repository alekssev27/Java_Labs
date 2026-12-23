package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataSampleTest {
    @Test
    void storesValidFields() {
        DataSample sample = new DataSample("S-1", "кот", "camera-1", 128, SampleStatus.READY);

        assertEquals("S-1", sample.getId());
        assertEquals("кот", sample.getLabel());
        assertEquals("camera-1", sample.getSource());
        assertEquals(128, sample.getFeatureCount());
        assertEquals(SampleStatus.READY, sample.getStatus());
    }

    @Test
    void rejectsBlankTextFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample(null, "cat", "camera", 1, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", " ", "camera", 1, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "", 1, SampleStatus.READY));
    }

    @Test
    void rejectsNonPositiveCountAndMissingStatus() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "camera", 0, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "camera", -1, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "camera", 1, null));
    }
}
