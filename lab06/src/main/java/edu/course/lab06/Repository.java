package edu.course.lab06;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Repository<ID, T> {
    private final Map<ID, T> storage = new LinkedHashMap<>();

    public void save(ID id, T entity) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
        storage.put(id, entity);
    }

    public Optional<T> findById(ID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        return Optional.ofNullable(storage.get(id));
    }

    public List<T> findAll() {
        return new ArrayList<>(storage.values());
    }

    public boolean deleteById(ID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        return storage.remove(id) != null;
    }

    public int size() {
        return storage.size();
    }
}
