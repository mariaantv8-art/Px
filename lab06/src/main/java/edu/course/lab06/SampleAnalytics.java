package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SampleAnalytics {

    public Map<SampleStatus, Integer> countByStatus(List<Sample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("Samples list cannot be null");
        }
        Map<SampleStatus, Integer> counts = new EnumMap<>(SampleStatus.class);
        for (Sample sample : samples) {
            SampleStatus status = sample.getStatus();
            int currentCount = counts.getOrDefault(status, 0);
            counts.put(status, currentCount + 1);
        }
        return counts;
    }

    public Set<String> findUniqueSources(List<Sample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("Samples list cannot be null");
        }
        Set<String> sources = new LinkedHashSet<>();
        for (Sample sample : samples) {
            sources.add(sample.getSource());
        }
        return sources;
    }

    public List<Sample> sortByFeatureCountAndId(List<Sample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("Samples list cannot be null");
        }
        List<Sample> sorted = new ArrayList<>(samples);
        Comparator<Sample> comparator = Comparator
                .comparingInt(Sample::getFeatureCount)
                .thenComparing(Sample::getId);
        sorted.sort(comparator);
        return sorted;
    }
}