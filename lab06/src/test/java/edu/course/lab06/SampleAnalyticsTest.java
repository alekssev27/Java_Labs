package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SampleAnalyticsTest {
    private final SampleAnalytics analytics = new SampleAnalytics();

    @Test
    void countsSamplesByStatus() {
        List<DataSample> samples = List.of(
                sample("S-1", "camera-1", 10, SampleStatus.READY),
                sample("S-2", "camera-2", 4, SampleStatus.PENDING),
                sample("S-3", "camera-1", 6, SampleStatus.READY));

        assertEquals(Map.of(SampleStatus.READY, 2, SampleStatus.PENDING, 1),
                analytics.countByStatus(samples));
    }

    @Test
    void returnsUniqueSources() {
        List<DataSample> samples = List.of(
                sample("S-1", "camera-1", 10, SampleStatus.READY),
                sample("S-2", "camera-2", 4, SampleStatus.PENDING),
                sample("S-3", "camera-1", 6, SampleStatus.READY));

        assertEquals(Set.of("camera-1", "camera-2"), analytics.uniqueSources(samples));
    }

    @Test
    void sortsCopyByFeaturesAndThenId() {
        DataSample second = sample("S-2", "camera-1", 8, SampleStatus.READY);
        DataSample first = sample("S-1", "camera-2", 8, SampleStatus.PENDING);
        DataSample smallest = sample("S-3", "camera-1", 2, SampleStatus.READY);
        List<DataSample> samples = new ArrayList<>(List.of(second, first, smallest));
        List<DataSample> original = new ArrayList<>(samples);

        List<DataSample> sorted = analytics.sortedByFeatureCountAndId(samples);

        assertEquals(List.of(smallest, first, second), sorted);
        assertEquals(original, samples);
        assertNotSame(samples, sorted);
    }

    @Test
    void handlesEmptyInput() {
        List<DataSample> samples = List.of();

        assertTrue(analytics.countByStatus(samples).isEmpty());
        assertTrue(analytics.uniqueSources(samples).isEmpty());
        assertTrue(analytics.sortedByFeatureCountAndId(samples).isEmpty());
    }

    @Test
    void handlesOneSampleWithoutChangingInput() {
        DataSample sample = sample("S-1", "camera-1", 128, SampleStatus.READY);
        List<DataSample> samples = new ArrayList<>(List.of(sample));

        assertEquals(Map.of(SampleStatus.READY, 1), analytics.countByStatus(samples));
        assertEquals(Set.of("camera-1"), analytics.uniqueSources(samples));
        assertEquals(List.of(sample), analytics.sortedByFeatureCountAndId(samples));
        assertEquals(List.of(sample), samples);
    }

    private DataSample sample(String id, String source, int features, SampleStatus status) {
        return new DataSample(id, "label", source, features, status);
    }
}
