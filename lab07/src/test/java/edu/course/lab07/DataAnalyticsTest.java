package edu.course.lab07;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataAnalyticsTest {

    private DataAnalytics analytics;
    private List<Observation> sampleObservations;

    @BeforeEach
    void setUp() {
        analytics = new DataAnalytics();
        sampleObservations = List.of(
                new Observation(ObservationStatus.VALIDATED, "sensor_b", " Anomaly ", 128),
                new Observation(ObservationStatus.VALIDATED, "sensor_a", "normal", 128),
                new Observation(ObservationStatus.RAW, "camera_1", "ANOMALY", 64),
                new Observation(ObservationStatus.REJECTED, "lidar_2", " Normal ", 256)
        );
    }

    @Test
    void testPreparatoryPartAndImmutability() {
        List<String> original = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> copyBefore = new ArrayList<>(original);

        List<String> result = analytics.processStrings(original);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(copyBefore, original, "Входной список не должен измениться");
    }

    @Test
    void testEmptyListCases() {
        List<Observation> empty = List.of();

        assertTrue(analytics.filterByStatus(empty, ObservationStatus.VALIDATED).isEmpty());
        assertTrue(analytics.getNormalizedLabels(empty).isEmpty());
        assertTrue(analytics.countByLabel(empty).isEmpty());
        assertTrue(analytics.findMaxFeatureObservation(empty).isEmpty());
        assertTrue(analytics.sortByFeaturesDescThenSource(empty).isEmpty());
        assertTrue(analytics.averageFeaturesByLabel(empty).isEmpty());
    }

    @Test
    void testSingleElementCase() {
        Observation single = new Observation(ObservationStatus.RAW, "api_feed", " Fraud ", 42);
        List<Observation> singleList = List.of(single);

        assertEquals(List.of(single), analytics.filterByStatus(singleList, ObservationStatus.RAW));
        assertEquals(List.of("fraud"), analytics.getNormalizedLabels(singleList));
        assertEquals(Map.of("fraud", 1L), analytics.countByLabel(singleList));
        assertEquals(Optional.of(single), analytics.findMaxFeatureObservation(singleList));
        assertEquals(List.of(single), analytics.sortByFeaturesDescThenSource(singleList));
    }

    @Test
    void testFilterByStatusAndEmptyFilterResult() {
        List<Observation> validated = analytics.filterByStatus(sampleObservations, ObservationStatus.VALIDATED);
        assertEquals(2, validated.size());
        assertTrue(validated.stream().allMatch(o -> o.status() == ObservationStatus.VALIDATED));

        // Проверка пустого результата при фильтрации
        List<Observation> none = analytics.filterByStatus(
                List.of(new Observation(ObservationStatus.RAW, "s1", "ok", 10)),
                ObservationStatus.REJECTED
        );
        assertTrue(none.isEmpty());
    }

    @Test
    void testNormalizedLabelsAndGrouping() {
        List<String> labels = analytics.getNormalizedLabels(sampleObservations);
        assertEquals(List.of("anomaly", "normal"), labels);

        Map<String, Long> counts = analytics.countByLabel(sampleObservations);
        assertEquals(2L, counts.get("anomaly"));
        assertEquals(2L, counts.get("normal"));
    }

    @Test
    void testFindMaxFeatureObservationBothOptionalCases() {
        // Случай 1: элемент найден
        Optional<Observation> maxOpt = analytics.findMaxFeatureObservation(sampleObservations);
        assertTrue(maxOpt.isPresent());
        assertEquals(256, maxOpt.orElseThrow().featureCount());
        assertEquals("lidar_2", maxOpt.orElseThrow().source());

        // Случай 2: максимального элемента нет (пустой список)
        Optional<Observation> emptyOpt = analytics.findMaxFeatureObservation(List.of());
        assertTrue(emptyOpt.isEmpty());
        assertEquals(-1, emptyOpt.map(Observation::featureCount).orElse(-1));
    }

    @Test
    void testSortByTwoKeysWithEqualPrimaryKeys() {
        List<Observation> input = new ArrayList<>(sampleObservations);
        List<Observation> copyBefore = new ArrayList<>(input);

        List<Observation> sorted = analytics.sortByFeaturesDescThenSource(input);

        // 256 -> 128 (sensor_a) -> 128 (sensor_b) -> 64
        assertEquals("lidar_2", sorted.get(0).source());
        assertEquals("sensor_a", sorted.get(1).source());
        assertEquals("sensor_b", sorted.get(2).source());
        assertEquals("camera_1", sorted.get(3).source());

        // Проверка отсутствия мутации входного списка
        assertEquals(copyBefore, input);
    }

    @Test
    void testAdditionalAverageFeaturesByLabel() {
        Map<String, Double> averages = analytics.averageFeaturesByLabel(sampleObservations);

        // anomaly: (128 + 64) / 2 = 96.0
        // normal: (128 + 256) / 2 = 192.0
        assertEquals(96.0, averages.get("anomaly"), 0.001);
        assertEquals(192.0, averages.get("normal"), 0.001);
    }
}
