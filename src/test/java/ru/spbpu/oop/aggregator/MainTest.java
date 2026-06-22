package ru.spbpu.oop.aggregator;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @Test
    void mainAutoModeRunsWithoutCrashing() throws Exception {
        Path out = Files.createTempFile("main-test-", ".json");
        Files.deleteIfExists(out);

        String[] args = {
                "--apis", "open_meteo",
                "--format", "json",
                "--output", out.toString(),
                "--duration", "1"
        };
        assertDoesNotThrow(() -> Main.main(args));

        Files.deleteIfExists(out);
    }
}