package edu.course.lab06;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {

    @Test
    void shouldSaveFindPreserveOrderAndDelete() {
        Repository<String, Sample> repo = new Repository<>();
        Sample s1 = new Sample("id-1", "cat", "cam1", 10, SampleStatus.READY);
        Sample s2 = new Sample("id-2", "dog", "cam2", 20, SampleStatus.PROCESSING);

        repo.save(s1.getId(), s1);
        repo.save(s2.getId(), s2);

        assertEquals(2, repo.size());
        assertEquals(Optional.of(s1), repo.findById("id-1"));
        assertEquals(Optional.empty(), repo.findById("unknown"));

        // Проверка сохранения порядка вставки
        assertEquals(List.of(s1, s2), repo.findAll());

        assertTrue(repo.deleteById("id-1"));
        assertFalse(repo.deleteById("id-1"));
        assertEquals(1, repo.size());
    }
}
