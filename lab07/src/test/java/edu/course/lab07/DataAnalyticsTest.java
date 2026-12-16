package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {
    private final DataAnalytics analytics = new DataAnalytics();

    @Test
    void filtersByStatusAndPreservesEncounterOrder() {
        DataSample pending = sample("S-1", "cat", "camera-1", 4, SampleStatus.PENDING);
        DataSample firstReady = sample("S-2", "dog", "camera-1", 8, SampleStatus.READY);
        DataSample secondReady = sample("S-3", "bird", "camera-2", 3, SampleStatus.READY);

        List<DataSample> result = analytics.filterByStatus(
                List.of(pending, firstReady, secondReady), SampleStatus.READY);

        assertEquals(List.of(firstReady, secondReady), result);
        assertTrue(analytics.filterByStatus(List.of(pending), SampleStatus.READY).isEmpty());
    }

    @Test
    void normalizesAndSortsLabelsKeepingDuplicates() {
        List<DataSample> samples = List.of(
                sample("S-1", "  CAT ", "camera-1", 4, SampleStatus.READY),
                sample("S-2", "Dog", "camera-1", 8, SampleStatus.PENDING),
                sample("S-3", "cat", "camera-2", 3, SampleStatus.READY),
                sample("S-4", " ЁЖ ", "camera-2", 2, SampleStatus.PENDING));

        assertEquals(List.of("cat", "cat", "dog", "ёж"),
                analytics.sortedNormalizedLabels(samples));
    }

    @Test
    void countsSamplesBySourceInSourceOrder() {
        List<DataSample> samples = List.of(
                sample("S-1", "cat", "camera-2", 4, SampleStatus.READY),
                sample("S-2", "dog", "camera-1", 8, SampleStatus.PENDING),
                sample("S-3", "bird", "camera-2", 3, SampleStatus.READY));

        Map<String, Long> counts = analytics.countBySource(samples);

        assertEquals(Map.of("camera-1", 1L, "camera-2", 2L), counts);
        assertEquals(List.of("camera-1", "camera-2"), new ArrayList<>(counts.keySet()));
    }

    @Test
    void findsSampleWithMaximumFeatureCount() {
        DataSample small = sample("S-1", "cat", "camera-1", 4, SampleStatus.READY);
        DataSample largest = sample("S-2", "dog", "camera-2", 128, SampleStatus.PENDING);
        DataSample medium = sample("S-3", "bird", "camera-1", 32, SampleStatus.READY);

        Optional<DataSample> maximum = analytics.maxByFeatureCount(List.of(small, largest, medium));

        assertTrue(maximum.isPresent());
        assertSame(largest, maximum.orElseThrow());
    }

    @Test
    void sortsByFeatureCountThenIdWithoutChangingOriginalOrder() {
        DataSample second = sample("S-2", "cat", "camera-1", 8, SampleStatus.READY);
        DataSample first = sample("S-1", "dog", "camera-1", 8, SampleStatus.PENDING);
        DataSample smallest = sample("S-3", "bird", "camera-2", 2, SampleStatus.READY);
        List<DataSample> samples = new ArrayList<>(List.of(second, first, smallest));
        List<DataSample> original = new ArrayList<>(samples);

        List<DataSample> result = analytics.sortedByFeatureCountAndId(samples);

        assertEquals(List.of(smallest, first, second), result);
        assertEquals(original, samples);
    }

    @Test
    void calculatesAverageFeatureCountForEachSource() {
        List<DataSample> samples = List.of(
                sample("S-1", "cat", "camera-2", 3, SampleStatus.READY),
                sample("S-2", "dog", "camera-1", 4, SampleStatus.PENDING),
                sample("S-3", "bird", "camera-2", 8, SampleStatus.READY));

        Map<String, Double> averages = analytics.averageFeaturesBySource(samples);

        assertEquals(4.0, averages.get("camera-1"));
        assertEquals(5.5, averages.get("camera-2"));
        assertEquals(List.of("camera-1", "camera-2"), new ArrayList<>(averages.keySet()));
    }

    @Test
    void returnsEmptyResultsForEmptyInput() {
        List<DataSample> samples = List.of();

        assertTrue(analytics.filterByStatus(samples, SampleStatus.READY).isEmpty());
        assertTrue(analytics.sortedNormalizedLabels(samples).isEmpty());
        assertTrue(analytics.countBySource(samples).isEmpty());
        assertTrue(analytics.maxByFeatureCount(samples).isEmpty());
        assertTrue(analytics.sortedByFeatureCountAndId(samples).isEmpty());
        assertTrue(analytics.averageFeaturesBySource(samples).isEmpty());
    }

    @Test
    void handlesOneSample() {
        DataSample only = sample("S-1", " CAT ", "camera-1", 128, SampleStatus.READY);
        List<DataSample> samples = List.of(only);

        assertEquals(List.of(only), analytics.filterByStatus(samples, SampleStatus.READY));
        assertEquals(List.of("cat"), analytics.sortedNormalizedLabels(samples));
        assertEquals(Map.of("camera-1", 1L), analytics.countBySource(samples));
        assertSame(only, analytics.maxByFeatureCount(samples).orElseThrow());
        assertEquals(List.of(only), analytics.sortedByFeatureCountAndId(samples));
        assertEquals(Map.of("camera-1", 128.0), analytics.averageFeaturesBySource(samples));
    }

    @Test
    void analyticsDoNotModifyMutableInput() {
        List<DataSample> samples = new ArrayList<>(List.of(
                sample("S-2", "dog", "camera-2", 8, SampleStatus.READY),
                sample("S-1", "cat", "camera-1", 4, SampleStatus.PENDING)));
        List<DataSample> original = new ArrayList<>(samples);

        analytics.filterByStatus(samples, SampleStatus.READY);
        analytics.sortedNormalizedLabels(samples);
        analytics.countBySource(samples);
        analytics.maxByFeatureCount(samples);
        analytics.sortedByFeatureCountAndId(samples);
        analytics.averageFeaturesBySource(samples);

        assertEquals(original, samples);
    }

    private DataSample sample(String id, String label, String source,
                              int featureCount, SampleStatus status) {
        return new DataSample(id, label, source, featureCount, status);
    }
}
