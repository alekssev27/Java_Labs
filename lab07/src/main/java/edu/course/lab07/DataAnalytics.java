package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class DataAnalytics {
    public List<DataSample> filterByStatus(List<DataSample> samples, SampleStatus status) {
        return samples.stream()
                .filter(sample -> sample.getStatus() == status)
                .toList();
    }

    public List<String> sortedNormalizedLabels(List<DataSample> samples) {
        return samples.stream()
                .map(sample -> sample.getLabel().strip().toLowerCase(Locale.ROOT))
                .sorted()
                .toList();
    }

    public Map<String, Long> countBySource(List<DataSample> samples) {
        return samples.stream()
                .collect(Collectors.groupingBy(
                        DataSample::getSource, TreeMap::new, Collectors.counting()));
    }

    public Optional<DataSample> maxByFeatureCount(List<DataSample> samples) {
        return samples.stream()
                .max(Comparator.comparingInt(DataSample::getFeatureCount));
    }

    public List<DataSample> sortedByFeatureCountAndId(List<DataSample> samples) {
        return samples.stream()
                .sorted(Comparator.comparingInt(DataSample::getFeatureCount)
                        .thenComparing(DataSample::getId))
                .toList();
    }

    public Map<String, Double> averageFeaturesBySource(List<DataSample> samples) {
        return samples.stream()
                .collect(Collectors.groupingBy(
                        DataSample::getSource, TreeMap::new,
                        Collectors.averagingInt(DataSample::getFeatureCount)));
    }
}
