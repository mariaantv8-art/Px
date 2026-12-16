package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class DataAnalytics {

    // Подготовительная часть
    public List<String> processStrings(List<String> source) {
        return source.stream()
                .filter(s -> s != null && !s.isBlank())
                .map(String::toUpperCase)
                .sorted(Comparator.comparingInt(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .toList();
    }

    // 1. Отфильтровать наблюдения по статусу
    public List<Observation> filterByStatus(List<Observation> observations, ObservationStatus targetStatus) {
        return observations.stream()
                .filter(obs -> obs.status() == targetStatus)
                .toList();
    }

    // 2. Получить отсортированный список нормализованных меток (без дубликатов, в нижнем регистре, без пробелов по краям)
    public List<String> getNormalizedLabels(List<Observation> observations) {
        return observations.stream()
                .map(Observation::label)
                .filter(label -> label != null && !label.isBlank())
                .map(label -> label.trim().toLowerCase())
                .distinct()
                .sorted()
                .toList();
    }

    // 3. Посчитать число наблюдений по нормализованной метке через groupingBy и counting
    public Map<String, Long> countByLabel(List<Observation> observations) {
        return observations.stream()
                .collect(Collectors.groupingBy(
                        obs -> obs.label().trim().toLowerCase(),
                        Collectors.counting()
                ));
    }

    // 4. Найти наблюдение с максимальным числом признаков и вернуть Optional
    public Optional<Observation> findMaxFeatureObservation(List<Observation> observations) {
        return observations.stream()
                .max(Comparator.comparingInt(Observation::featureCount));
    }

    // 5. Получить новый список наблюдений, отсортированный по двум ключам:
    // сначала по убыванию числа признаков, затем по источнику (source) по алфавиту
    public List<Observation> sortByFeaturesDescThenSource(List<Observation> observations) {
        return observations.stream()
                .sorted(Comparator.comparingInt(Observation::featureCount).reversed()
                        .thenComparing(Observation::source))
                .toList();
    }

    // Дополнительная часть: среднее число признаков по каждой метке (группе)
    public Map<String, Double> averageFeaturesByLabel(List<Observation> observations) {
        return observations.stream()
                .collect(Collectors.groupingBy(
                        obs -> obs.label().trim().toLowerCase(),
                        Collectors.averagingInt(Observation::featureCount)
                ));
    }
}
