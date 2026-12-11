package edu.course.lab06;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class SampleAnalyticsTest {

    @Test
    void shouldAnalyzeSamplesCorrectlyWithoutMutatingOriginalList() {
        Sample s1 = new Sample("id-2", "labelA", "camera_1", 15, SampleStatus.READY);
        Sample s2 = new Sample("id-1", "labelB", "camera_2", 15, SampleStatus.PROCESSING);
        Sample s3 = new Sample("id-3", "labelC", "camera_1", 8, SampleStatus.READY);

        List<Sample> original = List.of(s1, s2, s3);
        SampleAnalytics analytics = new SampleAnalytics();

        Map<SampleStatus, Integer> counts = analytics.countByStatus(original);
        assertEquals(2, counts.get(SampleStatus.READY));
        assertEquals(1, counts.get(SampleStatus.PROCESSING));
        assertNull(counts.get(SampleStatus.REJECTED));

        Set<String> sources = analytics.findUniqueSources(original);
        assertEquals(Set.of("camera_1", "camera_2"), sources);

        List<Sample> sorted = analytics.sortByFeatureCountAndId(original);
        assertEquals(List.of(s3, s2, s1), sorted);

        // Проверка, что исходный список не изменился
        assertEquals(List.of(s1, s2, s3), original);
    }
}
