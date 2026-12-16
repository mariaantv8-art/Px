package edu.course.lab08;

import java.util.Arrays;


public record DatasetChunkStats(double sum, double average) {

    public static DatasetChunkStats compute(double[] chunk) {
        if (chunk == null || chunk.length == 0) {
            throw new IllegalArgumentException("Dataset chunk must not be null or empty");
        }
        double sum = 0.0;
        for (double value : chunk) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Dataset chunk contains non-finite value: " + value);
            }
            sum += value;
        }
        double average = sum / chunk.length;
        return new DatasetChunkStats(sum, average);
    }

    public static double[] copyOf(double[] source) {
        return source == null ? null : Arrays.copyOf(source, source.length);
    }
}
