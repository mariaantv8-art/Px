package edu.course.lab07;

public record Observation(
        ObservationStatus status,
        String source,
        String label,
        int featureCount
) {
}
