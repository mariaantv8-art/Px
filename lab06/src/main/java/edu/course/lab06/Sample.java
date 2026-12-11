package edu.course.lab06;

import java.util.Objects;

public final class Sample {
    private final String id;
    private final String label;
    private final String source;
    private final int featureCount;
    private final SampleStatus status;

    public Sample(String id, String label, String source, int featureCount, SampleStatus status) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id cannot be blank");
        }
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("label cannot be blank");
        }
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("source cannot be blank");
        }
        if (featureCount <= 0) {
            throw new IllegalArgumentException("featureCount must be positive");
        }
        if (status == null) {
            throw new IllegalArgumentException("status cannot be null");
        }

        this.id = id;
        this.label = label;
        this.source = source;
        this.featureCount = featureCount;
        this.status = status;
    }

    public String getId() { return id; }
    public String getLabel() { return label; }
    public String getSource() { return source; }
    public int getFeatureCount() { return featureCount; }
    public SampleStatus getStatus() { return status; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Sample sample)) return false;
        return featureCount == sample.featureCount
                && Objects.equals(id, sample.id)
                && Objects.equals(label, sample.label)
                && Objects.equals(source, sample.source)
                && status == sample.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, label, source, featureCount, status);
    }
}
