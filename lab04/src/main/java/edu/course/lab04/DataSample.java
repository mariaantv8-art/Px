package edu.course.lab04;

import java.util.Objects;

public final class DataSample {
    private final String label;
    private final int featureCount;

    public DataSample(String label, int featureCount) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("label cannot be blank");
        }
        if (featureCount <= 0) {
            throw new IllegalArgumentException("featureCount must be positive");
        }
        this.label = label;
        this.featureCount = featureCount;
    }

    public String getLabel() {
        return label;
    }

    public int getFeatureCount() {
        return featureCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DataSample that)) return false;
        return featureCount == that.featureCount && Objects.equals(label, that.label);
    }

    @Override
    public int hashCode() {
        return Objects.hash(label, featureCount);
    }

    @Override
    public String toString() {
        return "DataSample{label='" + label + "', featureCount=" + featureCount + '}';
    }
}