package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PreparationTempDirTest {

    @TempDir
    Path tempDir;

    @Test
    void readFileAndParseValidNumbers() throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        Files.write(file, List.of("10", "bad", "20"), StandardCharsets.UTF_8);

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        assertEquals(List.of("10", "bad", "20"), lines);

        List<Integer> validNumbers = new ArrayList<>();
        for (String line : lines) {
            try {
                validNumbers.add(Integer.parseInt(line));
            } catch (NumberFormatException ignored) {
            }
        }

        assertEquals(List.of(10, 20), validNumbers);
    }

    @Test
    void badLineThrowsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> Integer.parseInt("bad"));
    }
}
