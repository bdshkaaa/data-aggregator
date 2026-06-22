package ru.spbpu.oop.aggregator.cli;

import org.junit.jupiter.api.Test;
import ru.spbpu.oop.aggregator.api.ApiRegistry;
import ru.spbpu.oop.aggregator.config.AppConfig;

import static org.junit.jupiter.api.Assertions.*;

class AutoModeRunnerTest {

    private final ApiRegistry registry = ApiRegistry.createDefault();

    @Test
    void parsesAllArgs() {
        String[] args = {
                "--apis", "open_meteo,coingecko",
                "--format", "json",
                "--output", "out.json",
                "--threads", "4",
                "--interval", "15",
                "--append", "true"
        };
        AppConfig cfg = new AutoModeRunner(registry, args).parseArgs();
        assertEquals(2, cfg.getApis().size());
        assertEquals("json", cfg.getFormat());
        assertEquals("out.json", cfg.getOutputFile());
        assertEquals(4, cfg.getMaxThreads());
        assertEquals(15, cfg.getIntervalSeconds());
        assertTrue(cfg.isAppend());
    }

    @Test
    void defaultsAreApplied() {
        String[] args = {
                "--apis", "open_meteo",
                "--format", "csv",
                "--output", "out.csv"
        };
        AppConfig cfg = new AutoModeRunner(registry, args).parseArgs();
        assertEquals(2, cfg.getMaxThreads());
        assertEquals(10, cfg.getIntervalSeconds());
        assertFalse(cfg.isAppend());
    }

    @Test
    void wrongFormatThrows() {
        String[] args = {"--apis", "x", "--format", "xml", "--output", "f"};
        assertThrows(IllegalArgumentException.class,
                () -> new AutoModeRunner(registry, args).parseArgs());
    }

    @Test
    void missingApiThrows() {
        String[] args = {"--format", "json", "--output", "f"};
        assertThrows(IllegalArgumentException.class,
                () -> new AutoModeRunner(registry, args).parseArgs());
    }
}