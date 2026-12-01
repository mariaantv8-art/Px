package edu.course.lab04;

import java.util.HashMap;
import java.util.Map;

public class SampleRegistry {
    private final Map<SampleId, DataSample> map = new HashMap<>();

    public void put(SampleId id, DataSample value) {
        if (id == null) {
            throw new IllegalArgumentException("id cannot be null");
        }
        map.put(id, value);
    }

    public DataSample get(SampleId id) {
        return map.get(id);
    }

    public void remove(SampleId id) {
        map.remove(id);
    }

    public boolean containsKey(SampleId id) {
        return map.containsKey(id);
    }

    public int size() {
        return map.size();
    }
}
