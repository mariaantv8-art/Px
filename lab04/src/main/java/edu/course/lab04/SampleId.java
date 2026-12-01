package edu.course.lab04;

import java.util.Objects;

public class SampleId {
    private final String dataset;
    private final int index;

    public SampleId(String dataset, int index) {
        if (dataset == null || dataset.isBlank()) {
            throw new IllegalArgumentException("dataset cannot be null or blank");
        }
        if (index < 0) {
            throw new IllegalArgumentException("index cannot be negative");
        }
        this.dataset = dataset;
        this.index = index;
    }

    public String getDataset() {
        return dataset;
    }

    public int getIndex() {
        return index;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SampleId that)) return false;
        return index == that.index && Objects.equals(dataset, that.dataset);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dataset, index);
    }

    @Override
    public String toString() {
        return "SampleId{dataset='" + dataset + "', index=" + index + '}';
    }
}
